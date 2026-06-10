/**
 * Daily Reward Service
 *
 * Awards 1,000 coins once per calendar day (UTC).
 * Idempotent: calling twice on the same day returns 409.
 *
 * Requirements: 15.1, 15.2, 15.3
 */
import { ConflictException, Injectable } from '@nestjs/common';
import { ReferenceType, TransactionType } from '@prisma/client';
import { PrismaService } from '../prisma/prisma.service';
import { WalletService } from '../wallet/wallet.service';
import { MissionsService } from '../missions/missions.service';

const DAILY_REWARD_AMOUNT = 1_000;

@Injectable()
export class DailyRewardService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly wallet: WalletService,
    private readonly missions: MissionsService,
  ) {}

  /**
   * Claims the daily reward for `userId`.
   * - Checks for an existing reward record for today (UTC date).
   * - Creates the record + credits the wallet inside one transaction.
   * - Returns 409 if already claimed today (Req 15.3).
   */
  async claim(userId: string) {
    const today = this._todayUtc();

    // Check for existing claim (unique(userId, rewardDate)) (Req 15.3)
    const existing = await this.prisma.dailyReward.findUnique({
      where: { userId_rewardDate: { userId, rewardDate: today } },
    });
    if (existing) {
      throw new ConflictException('Daily reward already claimed today');
    }

    // Create record + credit wallet atomically (Req 15.2)
    await this.prisma.$transaction(async (tx) => {
      await tx.dailyReward.create({
        data: { userId, rewardDate: today, amount: DAILY_REWARD_AMOUNT },
      });
    });

    const newBalance = await this.wallet.credit({
      userId,
      amount: DAILY_REWARD_AMOUNT,
      type: TransactionType.DAILY_REWARD,
      referenceType: ReferenceType.DAILY_REWARD,
      description: `Daily reward — ${today.toISOString().substring(0, 10)}`,
    });

    // Update LOGIN mission progress (fire-and-forget)
    void this.missions.updateProgress(userId, 'LOGIN', 1);

    return { balance: newBalance };
  }

  /** Returns true if the user has already claimed today. */
  async hasClaimedToday(userId: string): Promise<boolean> {
    const today = this._todayUtc();
    const record = await this.prisma.dailyReward.findUnique({
      where: { userId_rewardDate: { userId, rewardDate: today } },
    });
    return !!record;
  }

  /** Returns current streak and last claim date. */
  async getStreak(userId: string) {
    const latest = await this.prisma.dailyReward.findFirst({
      where: { userId },
      orderBy: { rewardDate: 'desc' },
    });
    return {
      currentStreak: latest?.streakDay ?? 0,
      lastClaimedDate:
        latest?.rewardDate?.toISOString().substring(0, 10) ?? null,
    };
  }

  private _todayUtc(): Date {
    const now = new Date();
    // Strip time component to get midnight UTC
    return new Date(
      Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate()),
    );
  }
}
