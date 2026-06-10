import { Module } from '@nestjs/common';
import { ThrottlerModule } from '@nestjs/throttler';
import { AppController } from './app.controller';
import { AppService } from './app.service';
import { AuthModule } from './auth/auth.module';
import { AppConfigModule } from './config/config.module';
import { GameModule } from './game/game.module';
import { PrismaModule } from './prisma/prisma.module';
import { RealtimeModule } from './realtime/realtime.module';
import { RedisModule } from './redis/redis.module';
import { RoomsModule } from './rooms/rooms.module';
import { UsersModule } from './users/users.module';
import { WalletModule } from './wallet/wallet.module';
import { AdminModule } from './admin/admin.module';
import { DailyRewardModule } from './daily-reward/daily-reward.module';
import { LeaderboardModule } from './leaderboard/leaderboard.module';
import { MissionsModule } from './missions/missions.module';
import { DepositModule } from './deposit/deposit.module';

@Module({
  imports: [
    AppConfigModule,
    PrismaModule,
    RedisModule,
    // Rate limiting: auth endpoints 5 req / 60s (Req 19.1)
    ThrottlerModule.forRoot([{ ttl: 60_000, limit: 5 }]),
    AuthModule,
    WalletModule,
    UsersModule,
    RoomsModule,
    GameModule,
    RealtimeModule,
    AdminModule,
    DailyRewardModule,
    LeaderboardModule,
    MissionsModule,
    DepositModule,
  ],
  controllers: [AppController],
  providers: [AppService],
})
export class AppModule {}
