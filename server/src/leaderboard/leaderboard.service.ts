/**
 * Leaderboard Service
 *
 * Provides daily top-10 winners (by net profit) and all-time top-10 (by balance).
 * Cached in Redis for 60s to avoid repeated heavy queries.
 *
 * Requirements: 14.1, 14.2
 */
import { Inject, Injectable } from '@nestjs/common';
import Redis from 'ioredis';
import { PrismaService } from '../prisma/prisma.service';
import { REDIS_CLIENT } from '../redis/redis.module';

const CACHE_TTL = 60; // seconds

@Injectable()
export class LeaderboardService {
  constructor(
    private readonly prisma: PrismaService,
    @Inject(REDIS_CLIENT) private readonly redis: Redis,
  ) {}

  /**
   * Top 10 players by total net profit today (UTC) (Req 14.1).
   * Cached for 60 s.
   */
  async getDailyLeaderboard() {
    const cacheKey = 'leaderboard:daily';
    const cached = await this.redis.get(cacheKey);
    if (cached) return JSON.parse(cached) as unknown[];

    const today = this._todayUtc();

    // Sum net result from GameHistory for today grouped by userId
    const rows = await this.prisma.gameHistory.groupBy({
      by: ['userId'],
      where: { createdAt: { gte: today } },
      _sum: { netResult: true, totalBet: true },
      orderBy: { _sum: { netResult: 'desc' } },
      take: 10,
    });

    // Attach usernames
    const userIds = rows.map((r) => r.userId);
    const users = await this.prisma.user.findMany({
      where: { id: { in: userIds } },
      select: { id: true, username: true, avatarUrl: true },
    });
    const userMap = Object.fromEntries(users.map((u) => [u.id, u]));

    const result = rows.map((r, i) => ({
      rank: i + 1,
      userId: r.userId,
      username: userMap[r.userId]?.username ?? 'Unknown',
      avatarUrl: userMap[r.userId]?.avatarUrl ?? null,
      netResult: r._sum.netResult ?? 0,
      totalBet: r._sum.totalBet ?? 0,
    }));

    await this.redis.set(cacheKey, JSON.stringify(result), 'EX', CACHE_TTL);
    return result;
  }

  /**
   * Top 10 players by current wallet balance (Req 14.2).
   * Cached for 60 s.
   */
  async getAllTimeLeaderboard() {
    const cacheKey = 'leaderboard:alltime';
    const cached = await this.redis.get(cacheKey);
    if (cached) return JSON.parse(cached) as unknown[];

    const wallets = await this.prisma.wallet.findMany({
      orderBy: { balance: 'desc' },
      take: 10,
      include: {
        user: { select: { id: true, username: true, avatarUrl: true } },
      },
    });

    const result = wallets.map((w, i) => ({
      rank: i + 1,
      userId: w.userId,
      username: w.user?.username ?? 'Unknown',
      avatarUrl: w.user?.avatarUrl ?? null,
      balance: w.balance,
    }));

    await this.redis.set(cacheKey, JSON.stringify(result), 'EX', CACHE_TTL);
    return result;
  }

  private _todayUtc(): Date {
    const now = new Date();
    return new Date(
      Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate()),
    );
  }
}
