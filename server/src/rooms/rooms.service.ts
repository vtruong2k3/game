/**
 * Rooms Service — room listing, detail, membership tracking.
 * Requirements: 5.1, 5.2, 5.3, 6.1, 6.2, 6.3, 6.4
 */
import {
  ForbiddenException,
  Inject,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { RoomStatus } from '@prisma/client';
import Redis from 'ioredis';
import { REDIS_CLIENT } from '../redis/redis.module';
import { PrismaService } from '../prisma/prisma.service';

@Injectable()
export class RoomsService {
  constructor(
    private readonly prisma: PrismaService,
    @Inject(REDIS_CLIENT) private readonly redis: Redis,
  ) {}

  /** List all ACTIVE rooms with current player count (Req 5.1) */
  async listRooms() {
    const rooms = await this.prisma.gameRoom.findMany({
      where: { status: RoomStatus.ACTIVE },
      orderBy: { createdAt: 'asc' },
    });

    // Read player count from Redis presence keys
    const roomsWithCount = await Promise.all(
      rooms.map(async (r) => {
        const keys = await this.redis.keys(`presence:${r.id}:*`);
        // Count only CONNECTED presence
        const statuses = keys.length > 0 ? await this.redis.mget(...keys) : [];
        const playerCount = statuses.filter((s) => s === 'CONNECTED').length;
        return {
          id: r.id,
          name: r.name,
          type: r.type,
          minBet: r.minBet,
          maxBet: r.maxBet,
          status: r.status,
          playerCount,
        };
      }),
    );

    return roomsWithCount;
  }

  /** Get a single room by id (Req 5.1) */
  async getRoom(roomId: string) {
    const room = await this.prisma.gameRoom.findUnique({
      where: { id: roomId },
    });
    if (!room) throw new NotFoundException('Room not found');
    return room;
  }

  /**
   * Validates that a user can join the room:
   *  - Room must exist and be ACTIVE
   *  - User must not be banned (Req 6.4)
   */
  async validateJoin(roomId: string, userId: string): Promise<void> {
    const room = await this.prisma.gameRoom.findUnique({
      where: { id: roomId },
    });
    if (!room || room.status !== RoomStatus.ACTIVE) {
      throw new NotFoundException('Room not found or not active');
    }

    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user || user.isBanned) {
      throw new ForbiddenException('You are banned from joining rooms');
    }
  }
}
