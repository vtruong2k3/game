/**
 * Missions Service — user mission tracking, progress update, and reward claim.
 *
 * Mission codes:
 *   LOGIN       — Daily: đăng nhập hàng ngày (target = 1)
 *   PLAY_GAMES  — Lifetime: chơi N ván (target từ MissionTemplate)
 *   TOTAL_BET   — Lifetime: đặt cược tổng amount
 *
 * Requirements: 13.1–13.5
 */
import {
  ConflictException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import {
  MissionStatus,
  MissionType,
  ReferenceType,
  TransactionType,
} from '@prisma/client';
import { PrismaService } from '../prisma/prisma.service';
import { WalletService } from '../wallet/wallet.service';

@Injectable()
export class MissionsService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly wallet: WalletService,
  ) {}

  /**
   * Returns all active missions for a user, upserting UserMission records
   * for any MissionTemplate the user hasn't tracked yet.
   */
  async getUserMissions(userId: string) {
    const templates = await this.prisma.missionTemplate.findMany({
      where: { isActive: true },
      orderBy: { createdAt: 'asc' },
    });

    const today = this._todayKey();

    // Upsert UserMission for each active template
    const missions = await Promise.all(
      templates.map(async (template) => {
        const dateKey =
          template.type === MissionType.DAILY ? today : 'LIFETIME';

        const userMission = await this.prisma.userMission.upsert({
          where: {
            userId_templateId_dateKey: {
              userId,
              templateId: template.id,
              dateKey,
            },
          },
          create: {
            userId,
            templateId: template.id,
            dateKey,
            currentValue: 0,
            status: MissionStatus.IN_PROGRESS,
          },
          update: {}, // no-op if already exists
          include: { template: true },
        });

        return {
          id: userMission.id,
          templateId: template.id,
          code: template.code,
          title: template.title,
          description: template.description,
          type: template.type,
          rewardAmount: template.rewardAmount,
          targetValue: template.targetValue,
          currentValue: userMission.currentValue,
          status: userMission.status,
          completedAt: userMission.completedAt,
          claimedAt: userMission.claimedAt,
        };
      }),
    );

    return missions;
  }

  /**
   * Claims the reward for a completed mission.
   * Returns 409 if already claimed, 400 if not completed yet.
   */
  async claimMission(userId: string, userMissionId: string) {
    const userMission = await this.prisma.userMission.findFirst({
      where: { id: userMissionId, userId },
      include: { template: true },
    });

    if (!userMission) throw new NotFoundException('Mission not found');

    if (userMission.status === MissionStatus.CLAIMED) {
      throw new ConflictException('Mission reward already claimed');
    }

    if (userMission.status !== MissionStatus.COMPLETED) {
      throw new ConflictException('Mission not completed yet');
    }

    const newBalance = await this.wallet.credit({
      userId,
      amount: userMission.template.rewardAmount,
      type: TransactionType.MISSION_REWARD,
      referenceType: ReferenceType.MISSION,
      referenceId: userMission.id,
      description: `Mission reward: ${userMission.template.title}`,
    });

    await this.prisma.userMission.update({
      where: { id: userMissionId },
      data: {
        status: MissionStatus.CLAIMED,
        claimedAt: new Date(),
      },
    });

    return {
      balance: newBalance,
      rewardAmount: userMission.template.rewardAmount,
    };
  }

  /**
   * Increments mission progress for a user by `delta` for missions with the
   * given `code`. Marks mission as COMPLETED if currentValue >= targetValue.
   *
   * Called internally after:
   *   - game.service.settleRound()  → code: PLAY_GAMES (delta=1), TOTAL_BET (delta=amount)
   *   - daily-reward.service.claim() → code: LOGIN (delta=1)
   */
  async updateProgress(userId: string, code: string, delta: number) {
    const template = await this.prisma.missionTemplate.findFirst({
      where: { code, isActive: true },
    });
    if (!template) return; // mission code not configured → skip silently

    const today = this._todayKey();
    const dateKey = template.type === MissionType.DAILY ? today : 'LIFETIME';

    const userMission = await this.prisma.userMission.upsert({
      where: {
        userId_templateId_dateKey: {
          userId,
          templateId: template.id,
          dateKey,
        },
      },
      create: {
        userId,
        templateId: template.id,
        dateKey,
        currentValue: delta,
        status:
          delta >= template.targetValue
            ? MissionStatus.COMPLETED
            : MissionStatus.IN_PROGRESS,
        completedAt: delta >= template.targetValue ? new Date() : undefined,
      },
      update: {},
    });

    // If already CLAIMED, don't update
    if (userMission.status === MissionStatus.CLAIMED) return;

    const newValue = userMission.currentValue + delta;
    const isNowCompleted = newValue >= template.targetValue;

    await this.prisma.userMission.update({
      where: { id: userMission.id },
      data: {
        currentValue: newValue,
        status: isNowCompleted
          ? MissionStatus.COMPLETED
          : MissionStatus.IN_PROGRESS,
        completedAt:
          isNowCompleted && !userMission.completedAt ? new Date() : undefined,
      },
    });
  }

  // ── Helpers ─────────────────────────────────────────────────────────────────

  /** Returns today's date as YYYY-MM-DD string (UTC). */
  private _todayKey(): string {
    const now = new Date();
    return now.toISOString().substring(0, 10);
  }
}
