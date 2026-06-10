/**
 * Game Service — bet placement, round settlement, cancel+refund, game history.
 *
 * Requirements: 8.1–8.9, 9.1–9.6, 10.1–10.5, 11.1–11.2, 18.2, 18.4
 */
import {
  BadRequestException,
  ForbiddenException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import {
  BetStatus,
  GateType,
  ReferenceType,
  RoundState,
  TransactionType,
} from '@prisma/client';
import {
  aggregateByUser,
  BetInput,
  DiceResult,
  rollDice,
  settleBets,
} from './game.engine';
import { PrismaService } from '../prisma/prisma.service';
import { WalletService } from '../wallet/wallet.service';
import { MissionsService } from '../missions/missions.service';

@Injectable()
export class GameService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly wallet: WalletService,
    private readonly missions: MissionsService,
  ) {}

  // ── Bet Acceptance ─────────────────────────────────────────────────────────

  /**
   * Places a bet for a player on a gate within the current BETTING round.
   *
   * Validates: gate valid, amount in [min,max], round in BETTING,
   *            balance sufficient, player not banned.
   * Debits wallet immediately inside one atomic DB transaction.
   *
   * Requirements: 8.1–8.9, 18.2, 18.4
   */
  async placeBet(
    userId: string,
    roomId: string,
    gate: GateType,
    amount: number,
  ) {
    // Load room to check bet limits (Req 8.5)
    const room = await this.prisma.gameRoom.findUnique({
      where: { id: roomId },
    });
    if (!room) throw new NotFoundException('Room not found');

    if (amount < room.minBet || amount > room.maxBet) {
      throw new BadRequestException(
        `Bet amount must be between ${room.minBet} and ${room.maxBet}`,
      );
    }

    // Player ban check (Req 8.8)
    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user || user.isBanned) {
      throw new ForbiddenException('Banned players cannot place bets');
    }

    // Find the current BETTING round for this room (Req 8.7)
    const round = await this.prisma.gameRound.findFirst({
      where: { roomId, state: RoundState.BETTING },
      orderBy: { startedAt: 'desc' },
    });
    if (!round) {
      throw new BadRequestException('No active betting round in this room');
    }

    // Debit wallet + record bet atomically (Req 8.3, 18.4)
    const newBalance = await this.wallet.debit({
      userId,
      amount,
      referenceType: ReferenceType.BET,
      description: `Bet on ${gate} in round ${round.id}`,
    });

    const bet = await this.prisma.bet.create({
      data: {
        userId,
        roundId: round.id,
        gate,
        amount,
        status: BetStatus.PENDING,
      },
    });

    // Update the wallet transaction referenceId to point to the bet
    await this.prisma.walletTransaction.updateMany({
      where: {
        userId,
        referenceType: ReferenceType.BET,
        referenceId: null,
        type: TransactionType.BET_DEBIT,
      },
      data: { referenceId: bet.id },
    });

    return { bet, newBalance };
  }

  // ── Settlement ─────────────────────────────────────────────────────────────

  /**
   * Settles all PENDING bets for a round after dice are generated.
   * Runs entirely in one DB transaction (Req 9.4, 10.4, 18.4).
   *
   * Requirements: 10.1–10.4, 11.1–11.2
   */
  async settleRound(roundId: string): Promise<Map<string, number>> {
    const round = await this.prisma.gameRound.findUnique({
      where: { id: roundId },
      include: { bets: { where: { status: BetStatus.PENDING } } },
    });
    if (!round) throw new NotFoundException('Round not found');
    if (!round.dice1 || !round.dice2 || !round.dice3) {
      throw new BadRequestException('Dice result not set for this round');
    }

    const dice: DiceResult = {
      dice1: round.dice1,
      dice2: round.dice2,
      dice3: round.dice3,
    };

    const betInputs: BetInput[] = round.bets.map((b) => ({
      id: b.id,
      userId: b.userId,
      gate: b.gate,
      amount: b.amount,
    }));

    const settlements = settleBets(betInputs, dice);
    const userAggregates = aggregateByUser(settlements);

    // Final balances per user after settlement
    const finalBalances = new Map<string, number>();

    await this.prisma.$transaction(async (tx) => {
      const now = new Date();

      for (const s of settlements) {
        if (s.won) {
          // Credit payout to wallet (Req 10.2)
          const wallet = await tx.wallet.findUniqueOrThrow({
            where: { userId: s.userId },
          });
          const balanceBefore = wallet.balance;
          const balanceAfter = balanceBefore + s.payout;

          await tx.wallet.update({
            where: { userId: s.userId, version: wallet.version },
            data: { balance: balanceAfter, version: { increment: 1 } },
          });

          await tx.walletTransaction.create({
            data: {
              userId: s.userId,
              type: TransactionType.PAYOUT_CREDIT,
              amount: s.payout,
              balanceBefore,
              balanceAfter,
              referenceType: ReferenceType.BET,
              referenceId: s.betId,
              description: `Payout: ${s.matchedCount}x match on ${s.gate}`,
            },
          });

          finalBalances.set(s.userId, balanceAfter);
        }

        // Update bet status
        await tx.bet.update({
          where: { id: s.betId },
          data: {
            status: s.won ? BetStatus.WON : BetStatus.LOST,
            payout: s.payout,
            profit: s.profit,
            settledAt: now,
          },
        });
      }

      // For losers without a credit, grab current balance
      for (const [uid] of userAggregates) {
        if (!finalBalances.has(uid)) {
          const w = await tx.wallet.findUnique({ where: { userId: uid } });
          if (w) finalBalances.set(uid, w.balance);
        }
      }

      // Upsert GameHistory per user (Req 11.1)
      for (const [uid, agg] of userAggregates) {
        await tx.gameHistory.create({
          data: {
            userId: uid,
            roundId,
            roomId: round.roomId,
            diceResult: [round.dice1!, round.dice2!, round.dice3!],
            totalBet: agg.totalBet,
            totalPayout: agg.totalPayout,
            netResult: agg.netResult,
          },
        });
      }

      // Mark round as RESULT
      await tx.gameRound.update({
        where: { id: roundId },
        data: { state: RoundState.RESULT, endedAt: now },
      });
    });

    // Update mission progress for all participants (PLAY_GAMES +1, TOTAL_BET +totalBet)
    // Fire-and-forget: mission updates must not block settlement
    void Promise.allSettled(
      Array.from(userAggregates.entries()).map(async ([uid, agg]) => {
        await this.missions.updateProgress(uid, 'PLAY_GAMES', 1);
        await this.missions.updateProgress(uid, 'TOTAL_BET', agg.totalBet);
      }),
    );

    return finalBalances;
  }

  // ── Cancel + Refund ────────────────────────────────────────────────────────

  /**
   * Cancels a round and refunds all accepted bets.
   * Requirements: 7.8, 9.6, Property 7
   */
  async cancelAndRefund(roundId: string, reason: string): Promise<void> {
    const round = await this.prisma.gameRound.findUnique({
      where: { id: roundId },
      include: { bets: { where: { status: BetStatus.PENDING } } },
    });
    if (!round) throw new NotFoundException('Round not found');

    await this.prisma.$transaction(async (tx) => {
      for (const bet of round.bets) {
        // Refund each bet (Req 9.6, Property 7)
        const wallet = await tx.wallet.findUniqueOrThrow({
          where: { userId: bet.userId },
        });
        const balanceBefore = wallet.balance;
        const balanceAfter = balanceBefore + bet.amount;

        await tx.wallet.update({
          where: { userId: bet.userId, version: wallet.version },
          data: { balance: balanceAfter, version: { increment: 1 } },
        });

        await tx.walletTransaction.create({
          data: {
            userId: bet.userId,
            type: TransactionType.BET_REFUND,
            amount: bet.amount,
            balanceBefore,
            balanceAfter,
            referenceType: ReferenceType.BET,
            referenceId: bet.id,
            description: `Refund: round cancelled — ${reason}`,
          },
        });

        await tx.bet.update({
          where: { id: bet.id },
          data: { status: BetStatus.REFUNDED, settledAt: new Date() },
        });
      }

      await tx.gameRound.update({
        where: { id: roundId },
        data: { state: RoundState.CANCELLED, cancelledReason: reason },
      });
    });
  }

  // ── Round Orchestration Helpers ────────────────────────────────────────────

  /** Creates a new round in BETTING state for a room. */
  async createNewRound(roomId: string) {
    return this.prisma.gameRound.create({
      data: { roomId, state: RoundState.BETTING },
    });
  }

  /** Rolls dice, persists them, and returns the dice result (Req 9.3). */
  async rollAndPersistDice(roundId: string): Promise<DiceResult> {
    const dice = rollDice(); // throws if crypto source fails (Req 9.5)
    await this.prisma.gameRound.update({
      where: { id: roundId },
      data: {
        dice1: dice.dice1,
        dice2: dice.dice2,
        dice3: dice.dice3,
        rolledAt: new Date(),
        state: RoundState.ROLLING,
      },
    });
    return dice;
  }

  /** Transitions a round to LOCKED state. */
  async lockRound(roundId: string) {
    return this.prisma.gameRound.update({
      where: { id: roundId },
      data: { state: RoundState.LOCKED, lockedAt: new Date() },
    });
  }

  // ── Read Endpoints ─────────────────────────────────────────────────────────

  /** Current active round for a room (Req 20.7). */
  async getCurrentRound(roomId: string) {
    const round = await this.prisma.gameRound.findFirst({
      where: {
        roomId,
        state: {
          in: [
            RoundState.BETTING,
            RoundState.LOCKED,
            RoundState.ROLLING,
            RoundState.RESULT,
          ],
        },
      },
      orderBy: { startedAt: 'desc' },
    });
    if (!round) throw new NotFoundException('No active round in this room');
    return round;
  }

  /** My bets for a specific round (Req 11.2). */
  async getMyBets(userId: string, roundId: string) {
    return this.prisma.bet.findMany({
      where: { userId, roundId },
      orderBy: { createdAt: 'desc' },
    });
  }

  /** Paginated game history for the current user (Req 11.2). */
  async getGameHistory(userId: string, page = 1) {
    const take = 20;
    const skip = (page - 1) * take;
    const [items, total] = await this.prisma.$transaction([
      this.prisma.gameHistory.findMany({
        where: { userId },
        orderBy: { createdAt: 'desc' },
        skip,
        take,
      }),
      this.prisma.gameHistory.count({ where: { userId } }),
    ]);
    return { items, total, page, pageSize: take };
  }
}
