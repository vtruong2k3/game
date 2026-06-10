/**
 * Redis module — provides an ioredis client as an injectable token.
 *
 * Requirement: 19.1, 19.2, 19.3, 23.2
 */
import { Module } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import Redis from 'ioredis';

export const REDIS_CLIENT = 'REDIS_CLIENT';

@Module({
  providers: [
    {
      provide: REDIS_CLIENT,
      inject: [ConfigService],
      useFactory: (config: ConfigService) =>
        new Redis({
          host: config.getOrThrow<string>('REDIS_HOST'),
          port: config.getOrThrow<number>('REDIS_PORT'),
        }),
    },
  ],
  exports: [REDIS_CLIENT],
})
export class RedisModule {}
