import { Module } from '@nestjs/common';
import { WalletModule } from '../wallet/wallet.module';
import { MissionsModule } from '../missions/missions.module';
import { GameController } from './game.controller';
import { GameService } from './game.service';

@Module({
  imports: [WalletModule, MissionsModule],
  controllers: [GameController],
  providers: [GameService],
  exports: [GameService],
})
export class GameModule {}
