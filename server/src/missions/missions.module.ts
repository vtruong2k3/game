import { Module } from '@nestjs/common';
import { PrismaModule } from '../prisma/prisma.module';
import { WalletModule } from '../wallet/wallet.module';
import { MissionsController } from './missions.controller';
import { MissionsService } from './missions.service';

@Module({
  imports: [PrismaModule, WalletModule],
  controllers: [MissionsController],
  providers: [MissionsService],
  exports: [MissionsService], // exported so GameService & DailyRewardService can call updateProgress
})
export class MissionsModule {}
