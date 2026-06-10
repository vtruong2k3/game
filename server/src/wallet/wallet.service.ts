/**
 * Wallet Service — the authoritative ledger core.
 *
 * All balance mutations run inside `prisma.$transaction` with optimistic
 * locking on `Wallet.version` to prevent concurrent over-draws.  Every
 * mutation writes one `WalletTransaction` row recording `balanceBefore`,
 * `balanceAfter`, signed `amount`, `referenceType`, and optional
 * `referenceId` so the invariant sum(transactions.amount) == balance holds.
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 8.3, 16.6, 18.4, 21.3
 */
import {
  BadRequestException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { ReferenceType, TransactionType } from '@prisma/client';
import { PrismaService } from '../prisma/prisma.service';

const MAX_OPTIMISTIC_RETRIES = 5;

export interface DebitOptions {
  userId: string;
  amount: number; // positive integer
  referenceType: ReferenceType;
  referenceId?: string;
  description?: string;
}

export interface CreditOptions {
  userId: string;
  amount: number; // positive integer
  type: TransactionType; // PAYOUT_CREDIT | DAILY_REWARD | INITIAL_GRANT | ADMIN_ADJUSTMENT
  referenceType: ReferenceType;
  referenceId?: string;
  description?: string;
}

export interface AdjustOptions {
  userId: string;
  amount: number; // signed integer — positive credit, negative debit
  reason?: string;
}

@Injectable()
export class WalletService {
  constructor(private readonly prisma: PrismaService) {}

  // ── Public read API ────────────────────────────────────────────────────────

  /** Returns the current virtual-coin balance for a player. (Req 4.1) */
  async getBalance(userId: string): Promise<{ balance: number }> {
    const wallet = await this.prisma.wallet.findUnique({ where: { userId } });
    if (!wallet) throw new NotFoundException('Wallet not found');
    return { balance: wallet.balance };
  }

  /**
   * Returns paginated wallet transactions ordered newest-first. (Req 4.2)
   * Page size is fixed at 20 records.
   */
  async getTransactions(userId: string, page = 1, limit = 20) {
    const take = limit;
    const skip = (page - 1) * take;
    const [items, total] = await this.prisma.$transaction([
      this.prisma.walletTransaction.findMany({
        where: { userId },
        orderBy: { createdAt: 'desc' },
        skip,
        take,
      }),
      this.prisma.walletTransaction.count({ where: { userId } }),
    ]);
    return { items, total, page, pageSize: take };
  }

  // ── Internal mutation API (used by Auth, Game, Reward) ─────────────────────

  /**
   * Debits `amount` from the player's wallet inside an atomic transaction.
   * Rejects if balance would go negative (Req 4.5, 8.4).
   * Optimistic-lock retry on concurrent version conflicts (Req 18.4).
   */
  async debit(opts: DebitOptions): Promise<number> {
    return this._withOptimisticRetry(async () => {
      return this.prisma.$transaction(async (tx) => {
        const wallet = await tx.wallet.findUniqueOrThrow({
          where: { userId: opts.userId },
        });

        if (wallet.balance < opts.amount) {
          throw new BadRequestException('Insufficient balance');
        }

        const balanceBefore = wallet.balance;
        const balanceAfter = balanceBefore - opts.amount;

        await tx.wallet.update({
          where: { userId: opts.userId, version: wallet.version },
          data: { balance: balanceAfter, version: { increment: 1 } },
        });

        await tx.walletTransaction.create({
          data: {
            userId: opts.userId,
            type: TransactionType.BET_DEBIT,
            amount: -opts.amount,
            balanceBefore,
            balanceAfter,
            referenceType: opts.referenceType,
            referenceId: opts.referenceId,
            description: opts.description,
          },
        });

        return balanceAfter;
      });
    });
  }

  /**
   * Credits `amount` to the player's wallet.
   * Used for payouts, daily rewards, initial grants, and admin adjustments.
   */
  async credit(opts: CreditOptions): Promise<number> {
    return this._withOptimisticRetry(async () => {
      return this.prisma.$transaction(async (tx) => {
        const wallet = await tx.wallet.findUniqueOrThrow({
          where: { userId: opts.userId },
        });

        const balanceBefore = wallet.balance;
        const balanceAfter = balanceBefore + opts.amount;

        await tx.wallet.update({
          where: { userId: opts.userId, version: wallet.version },
          data: { balance: balanceAfter, version: { increment: 1 } },
        });

        await tx.walletTransaction.create({
          data: {
            userId: opts.userId,
            type: opts.type,
            amount: opts.amount,
            balanceBefore,
            balanceAfter,
            referenceType: opts.referenceType,
            referenceId: opts.referenceId,
            description: opts.description,
          },
        });

        return balanceAfter;
      });
    });
  }

  /**
   * Refunds a bet: credits `amount` with type BET_REFUND.
   * Used when a Round is CANCELLED (Req 7.8, 9.6).
   */
  async refund(opts: DebitOptions): Promise<number> {
    return this.credit({
      userId: opts.userId,
      amount: opts.amount,
      type: TransactionType.BET_REFUND,
      referenceType: opts.referenceType,
      referenceId: opts.referenceId,
      description: opts.description ?? 'Round cancelled — bet refunded',
    });
  }

  /**
   * Admin-initiated signed balance adjustment (Req 16.5, 16.6).
   * Rejects if the result would go below zero.
   */
  async adjust(opts: AdjustOptions): Promise<number> {
    return this._withOptimisticRetry(async () => {
      return this.prisma.$transaction(async (tx) => {
        const wallet = await tx.wallet.findUniqueOrThrow({
          where: { userId: opts.userId },
        });

        const balanceBefore = wallet.balance;
        const balanceAfter = balanceBefore + opts.amount;

        if (balanceAfter < 0) {
          throw new BadRequestException(
            'Adjustment would reduce balance below zero',
          );
        }

        await tx.wallet.update({
          where: { userId: opts.userId, version: wallet.version },
          data: { balance: balanceAfter, version: { increment: 1 } },
        });

        await tx.walletTransaction.create({
          data: {
            userId: opts.userId,
            type: TransactionType.ADMIN_ADJUSTMENT,
            amount: opts.amount,
            balanceBefore,
            balanceAfter,
            referenceType: ReferenceType.ADMIN,
            description: opts.reason,
          },
        });

        return balanceAfter;
      });
    });
  }

  /**
   * Creates the initial wallet for a newly-registered player (Req 1.6).
   * Must be called inside an existing Prisma transaction (tx).
   */
  async createWalletForNewUser(
    tx: Omit<
      PrismaService,
      '$connect' | '$disconnect' | '$on' | '$transaction' | '$use' | '$extends'
    >,
    userId: string,
    initialBalance: number,
  ): Promise<void> {
    await tx.wallet.create({
      data: { userId, balance: initialBalance },
    });
    await tx.walletTransaction.create({
      data: {
        userId,
        type: TransactionType.INITIAL_GRANT,
        amount: initialBalance,
        balanceBefore: 0,
        balanceAfter: initialBalance,
        referenceType: ReferenceType.REGISTRATION,
        description: 'Initial grant on registration',
      },
    });
  }

  // ── Private helpers ────────────────────────────────────────────────────────

  /**
   * Retries the supplied async operation up to MAX_OPTIMISTIC_RETRIES times
   * when Prisma throws a P2025 (record not found after version mismatch).
   */
  private async _withOptimisticRetry<T>(fn: () => Promise<T>): Promise<T> {
    let lastError: unknown;
    for (let attempt = 0; attempt < MAX_OPTIMISTIC_RETRIES; attempt++) {
      try {
        return await fn();
      } catch (err: unknown) {
        // P2025 = "Record to update not found" — version mismatch
        if (
          err &&
          typeof err === 'object' &&
          'code' in err &&
          (err as { code: string }).code === 'P2025'
        ) {
          lastError = err;
          continue;
        }
        throw err;
      }
    }
    throw lastError;
  }
}
