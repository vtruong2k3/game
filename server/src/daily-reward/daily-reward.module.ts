import { Module } from '@nestjs/common';
import { WalletModule } from '../wallet/wallet.module';
import { MissionsModule } from '../missions/missions.module';
import { DailyRewardController } from './daily-reward.controller';
import { DailyRewardService } from './daily-reward.service';

@Module({
  imports: [WalletModule, MissionsModule],
  controllers: [DailyRewardController],
  providers: [DailyRewardService],
  exports: [DailyRewardService],
})
export class DailyRewardModule {}
