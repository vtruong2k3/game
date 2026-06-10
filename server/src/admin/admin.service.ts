/**
 * Admin Service — platform management operations.
 *
 * All endpoints are protected by JwtAccessGuard + @Roles(UserRole.ADMIN).
 *
 * Requirements: 16.1–16.7, 17.1–17.2
 */
import { Injectable, NotFoundException } from '@nestjs/common';
import { PrismaService } from '../prisma/prisma.service';
import { WalletService } from '../wallet/wallet.service';
import { AdjustWalletDto } from './dto/adjust-wallet.dto';

export interface DailyAnalyticsResult {
  date: string;
  newRegistrations: number;
  totalBetsCount: number;
  totalBetAmount: number;
  totalPayout: number;
  houseProfit: number;
}

@Injectable()
export class AdminService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly wallet: WalletService,
  ) {}

  // ── User Management ────────────────────────────────────────────────────────

  /** Paginated user list with search by username/email (Req 16.1). */
  async listUsers(page: number, search?: string) {
    const take = 20;
    const skip = (page - 1) * take;
    const where = search
      ? {
          OR: [
            { username: { contains: search, mode: 'insensitive' as const } },
            { email: { contains: search, mode: 'insensitive' as const } },
          ],
        }
      : {};

    const [items, total] = await this.prisma.$transaction([
      this.prisma.user.findMany({
        where,
        skip,
        take,
        orderBy: { createdAt: 'desc' },
        select: {
          id: true,
          email: true,
          username: true,
          role: true,
          isBanned: true,
          createdAt: true,
          wallet: { select: { balance: true } },
        },
      }),
      this.prisma.user.count({ where }),
    ]);

    return { items, total, page, pageSize: take };
  }

  /** Get single user detail (Req 16.2). */
  async getUser(userId: string) {
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      select: {
        id: true,
        email: true,
        username: true,
        role: true,
        isBanned: true,
        createdAt: true,
        updatedAt: true,
        wallet: {
          select: {
            balance: true,
          },
        },
        transactions: {
          orderBy: { createdAt: 'desc' },
          take: 10,
        },
      },
    });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }

  /** Ban or unban a player (Req 16.3). */
  async setBanned(userId: string, isBanned: boolean) {
    await this._assertUserExists(userId);
    return this.prisma.user.update({
      where: { id: userId },
      data: { isBanned },
      select: { id: true, username: true, isBanned: true },
    });
  }

  // ── Wallet Management ──────────────────────────────────────────────────────

  /** Admin-initiated signed wallet adjustment (Req 16.4, 16.5). */
  async adjustWallet(userId: string, dto: AdjustWalletDto) {
    await this._assertUserExists(userId);
    const newBalance = await this.wallet.adjust({
      userId,
      amount: dto.amount,
      reason: dto.reason,
    });
    return { userId, newBalance };
  }

  // ── Analytics ─────────────────────────────────────────────────────────────

  /**
   * Platform daily analytics (Req 17.1, 17.2):
   * - New registrations today
   * - Active players today (placed at least 1 bet)
   * - Total bets placed today
   * - House profit today (sum of lost bets − sum of payouts)
   */
  async getDailyAnalytics() {
    const today = this._todayUtc();

    const [newUsers, activePlayers, betStats] = await Promise.all([
      // New registrations
      this.prisma.user.count({ where: { createdAt: { gte: today } } }),

      // Active players (distinct users with at least 1 bet today)
      this.prisma.bet.groupBy({
        by: ['userId'],
        where: { createdAt: { gte: today } },
        _count: { id: true },
      }),

      // Bet stats: total bets, total payout (WON bets)
      this.prisma.bet.aggregate({
        where: { createdAt: { gte: today } },
        _count: { id: true },
        _sum: { amount: true, payout: true },
      }),
    ]);

    const totalBetAmount = betStats._sum.amount ?? 0;
    const totalPayout = betStats._sum.payout ?? 0;
    const houseProfit = totalBetAmount - totalPayout;

    return {
      date: today.toISOString().substring(0, 10),
      newRegistrations: newUsers,
      activePlayers: activePlayers.length,
      totalBetsCount: betStats._count.id,
      totalBetAmount,
      totalPayout,
      houseProfit,
    };
  }
  /** Get analytics for the last N days (Req 17.2). */
  async getRecentAnalytics(days = 7): Promise<DailyAnalyticsResult[]> {
    const results: DailyAnalyticsResult[] = [];
    for (let i = 0; i < days; i++) {
      const date = this._daysAgoUtc(i);
      const nextDate = this._daysAgoUtc(i - 1);

      const [newUsers, betStats] = await Promise.all([
        this.prisma.user.count({
          where: { createdAt: { gte: date, lt: nextDate } },
        }),
        this.prisma.bet.aggregate({
          where: { createdAt: { gte: date, lt: nextDate } },
          _count: { id: true },
          _sum: { amount: true, payout: true },
        }),
      ]);

      const totalBetAmount = betStats._sum.amount ?? 0;
      const totalPayout = betStats._sum.payout ?? 0;

      results.push({
        date: date.toISOString().substring(0, 10),
        newRegistrations: newUsers,
        totalBetsCount: betStats._count.id,
        totalBetAmount,
        totalPayout,
        houseProfit: totalBetAmount - totalPayout,
      });
    }
    return results;
  }

  // ── Helpers ────────────────────────────────────────────────────────────────

  private async _assertUserExists(userId: string) {
    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }

  private _todayUtc(): Date {
    const now = new Date();
    return new Date(
      Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate()),
    );
  }

  private _daysAgoUtc(daysAgo: number): Date {
    const d = this._todayUtc();
    d.setUTCDate(d.getUTCDate() - daysAgo);
    return d;
  }
}
