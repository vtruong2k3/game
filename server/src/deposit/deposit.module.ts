import { Module } from '@nestjs/common';
import { PrismaModule } from '../prisma/prisma.module';
import { WalletModule } from '../wallet/wallet.module';
import { DepositController } from './deposit.controller';
import { DepositService } from './deposit.service';

@Module({
  imports: [PrismaModule, WalletModule],
  controllers: [DepositController],
  providers: [DepositService],
})
export class DepositModule {}
