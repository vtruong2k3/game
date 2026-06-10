import { BadRequestException } from '@nestjs/common';
import { Test, TestingModule } from '@nestjs/testing';
import { PrismaService } from '../prisma/prisma.service';
import { WalletService } from './wallet.service';
import { ReferenceType, TransactionType } from '@prisma/client';

describe('WalletService', () => {
  let service: WalletService;
  type MockPrisma = {
    $transaction: jest.Mock;
    wallet: {
      findUniqueOrThrow: jest.Mock;
      update: jest.Mock;
    };
    walletTransaction: {
      create: jest.Mock;
    };
  };
  let prisma: MockPrisma;

  beforeEach(async () => {
    // Create a mock Prisma service
    prisma = {
      $transaction: jest.fn((cb: (p: MockPrisma) => unknown) => cb(prisma)),
      wallet: {
        findUniqueOrThrow: jest.fn(),
        update: jest.fn(),
      },
      walletTransaction: {
        create: jest.fn(),
      },
    };

    const module: TestingModule = await Test.createTestingModule({
      providers: [
        WalletService,
        {
          provide: PrismaService,
          useValue: prisma,
        },
      ],
    }).compile();

    service = module.get<WalletService>(WalletService);
  });

  it('should be defined', () => {
    expect(service).toBeDefined();
  });

  describe('debit', () => {
    it('should throw BadRequestException if balance is insufficient', async () => {
      prisma.wallet.findUniqueOrThrow.mockResolvedValue({
        balance: 50,
        version: 1,
      });

      await expect(
        service.debit({
          userId: '1',
          amount: 100,
          referenceType: ReferenceType.BET,
          description: 'Test debit',
        }),
      ).rejects.toThrow(BadRequestException);
    });

    it('should deduct amount and increment version if balance is sufficient', async () => {
      prisma.wallet.findUniqueOrThrow.mockResolvedValue({
        balance: 200,
        version: 1,
      });
      prisma.wallet.update.mockResolvedValue({ balance: 100, version: 2 });
      prisma.walletTransaction.create.mockResolvedValue({});

      const newBalance = await service.debit({
        userId: '1',
        amount: 100,
        referenceType: ReferenceType.BET,
        description: 'Test debit',
      });

      expect(newBalance).toBe(100);
      expect(prisma.wallet.update).toHaveBeenCalledWith({
        where: { userId: '1', version: 1 },
        data: { balance: 100, version: { increment: 1 } },
      });
      expect(prisma.walletTransaction.create).toHaveBeenCalledWith({
        data: expect.objectContaining({
          type: TransactionType.BET_DEBIT,
          amount: -100, // Debit is signed negative
          balanceBefore: 200,
          balanceAfter: 100,
        }),
      });
    });
  });

  describe('credit', () => {
    it('should add amount to balance', async () => {
      prisma.wallet.findUniqueOrThrow.mockResolvedValue({
        balance: 50,
        version: 1,
      });
      prisma.wallet.update.mockResolvedValue({ balance: 150, version: 2 });

      const newBalance = await service.credit({
        userId: '1',
        amount: 100,
        type: TransactionType.PAYOUT_CREDIT,
        referenceType: ReferenceType.BET,
      });

      expect(newBalance).toBe(150);
      expect(prisma.wallet.update).toHaveBeenCalledWith({
        where: { userId: '1', version: 1 },
        data: { balance: 150, version: { increment: 1 } },
      });
    });
  });
});
