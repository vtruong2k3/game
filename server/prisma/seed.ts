/**
 * Database seed script.
 *
 * Creates the baseline data the platform needs to operate:
 *  - One Normal_Room   (minBet 100,  maxBet 10,000)   — Requirement 5.2
 *  - One HighRoller_Room (minBet 1,000, maxBet 100,000) — Requirement 5.3
 *  - One ADMIN user with a bcrypt-hashed password and a funded wallet
 *
 * The script is idempotent: re-running it upserts the rooms and the admin
 * account instead of creating duplicates, so it is safe to run after every
 * migration (Requirement 21.2).
 *
 * Run with: `pnpm prisma:seed` (or `prisma db seed`).
 */
import {
  PrismaClient,
  RoomType,
  TransactionType,
  UserRole,
  ReferenceType,
  MissionType,
} from '@prisma/client';
import { PrismaPg } from '@prisma/adapter-pg';
import * as bcrypt from 'bcrypt';
import 'dotenv/config';

const adapter = new PrismaPg({ connectionString: process.env.DATABASE_URL });
const prisma = new PrismaClient({ adapter });

const BCRYPT_COST = 12;
const ADMIN_INITIAL_BALANCE = 10_000;

const ADMIN_EMAIL = process.env.SEED_ADMIN_EMAIL ?? 'admin@baucua.local';
const ADMIN_USERNAME = process.env.SEED_ADMIN_USERNAME ?? 'admin';
const ADMIN_PASSWORD = process.env.SEED_ADMIN_PASSWORD ?? 'ChangeMe123!';

async function seedRooms(): Promise<void> {
  // Normal_Room — Requirement 5.2
  await prisma.gameRoom.upsert({
    where: { id: 'normal-room-default' },
    update: {
      name: 'Normal Room',
      type: RoomType.NORMAL,
      minBet: 100,
      maxBet: 10_000,
    },
    create: {
      id: 'normal-room-default',
      name: 'Normal Room',
      type: RoomType.NORMAL,
      minBet: 100,
      maxBet: 10_000,
    },
  });

  // HighRoller_Room — Requirement 5.3
  await prisma.gameRoom.upsert({
    where: { id: 'high-roller-room-default' },
    update: {
      name: 'High Roller Room',
      type: RoomType.HIGH_ROLLER,
      minBet: 1_000,
      maxBet: 100_000,
    },
    create: {
      id: 'high-roller-room-default',
      name: 'High Roller Room',
      type: RoomType.HIGH_ROLLER,
      minBet: 1_000,
      maxBet: 100_000,
    },
  });

  console.log('Seeded rooms: Normal (100/10,000), HighRoller (1,000/100,000)');
}

async function seedAdmin(): Promise<void> {
  const existing = await prisma.user.findUnique({
    where: { email: ADMIN_EMAIL },
  });
  if (existing) {
    console.log(`Admin user already exists (${ADMIN_EMAIL}); skipping.`);
    return;
  }

  const passwordHash = await bcrypt.hash(ADMIN_PASSWORD, BCRYPT_COST);

  // Create the admin, their wallet, and the backing ledger entry atomically so
  // the sum-of-transactions == balance invariant holds (Requirement 21.3).
  await prisma.$transaction(async (tx) => {
    const admin = await tx.user.create({
      data: {
        email: ADMIN_EMAIL,
        username: ADMIN_USERNAME,
        passwordHash,
        role: UserRole.ADMIN,
        wallet: {
          create: { balance: ADMIN_INITIAL_BALANCE },
        },
      },
    });

    await tx.walletTransaction.create({
      data: {
        userId: admin.id,
        type: TransactionType.INITIAL_GRANT,
        amount: ADMIN_INITIAL_BALANCE,
        balanceBefore: 0,
        balanceAfter: ADMIN_INITIAL_BALANCE,
        referenceType: ReferenceType.REGISTRATION,
        description: 'Initial grant (admin seed)',
      },
    });
  });

  console.log(
    `Seeded admin user: ${ADMIN_EMAIL} (username: ${ADMIN_USERNAME})`,
  );
}

async function seedMissions(): Promise<void> {
  const missions = [
    {
      code: 'LOGIN',
      title: 'Đăng nhập hàng ngày',
      description: 'Nhận thưởng mỗi ngày khi bạn đăng nhập vào game.',
      type: MissionType.DAILY,
      rewardAmount: 500,
      targetValue: 1,
    },
    {
      code: 'PLAY_GAMES',
      title: 'Chơi 5 ván',
      description: 'Hoàn thành 5 ván cược bất kỳ.',
      type: MissionType.LIFETIME,
      rewardAmount: 2000,
      targetValue: 5,
    },
    {
      code: 'TOTAL_BET',
      title: 'Đặt cược tổng cộng 100k',
      description: 'Tích lũy tổng số tiền cược đạt 100.000 xu.',
      type: MissionType.LIFETIME,
      rewardAmount: 5000,
      targetValue: 100000,
    },
  ];

  for (const m of missions) {
    await prisma.missionTemplate.upsert({
      where: { code: m.code },
      update: m,
      create: m,
    });
  }
  console.log('Seeded mission templates.');
}

async function main(): Promise<void> {
  await seedRooms();
  await seedAdmin();
  await seedMissions();
}

main()
  .then(async () => {
    await prisma.$disconnect();
  })
  .catch(async (error) => {
    console.error('Seed failed:', error);
    await prisma.$disconnect();
    process.exit(1);
  });
