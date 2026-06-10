/**
 * Rooms module — room listing and membership.
 * Requirements: 5.1, 5.2, 5.3, 6.4
 */
import { Module } from '@nestjs/common';
import { RedisModule } from '../redis/redis.module';
import { RoomsController } from './rooms.controller';
import { RoomsService } from './rooms.service';

@Module({
  imports: [RedisModule],
  controllers: [RoomsController],
  providers: [RoomsService],
  exports: [RoomsService],
})
export class RoomsModule {}
