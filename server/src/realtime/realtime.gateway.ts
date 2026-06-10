/**
 * Realtime Gateway — Socket.io gateway for the Bầu Cua game.
 *
 * Handles authenticated WebSocket connections, room membership,
 * per-room round orchestration, and bet placement over socket.
 *
 * Requirements: 6.1–6.7, 7.1–7.8, 8.1, 8.9, 12.1–12.3, 19.2, 22.1
 */
import {
  ConnectedSocket,
  MessageBody,
  OnGatewayConnection,
  OnGatewayDisconnect,
  SubscribeMessage,
  WebSocketGateway,
  WebSocketServer,
  WsException,
} from '@nestjs/websockets';
import { GateType } from '@prisma/client';
import { Server, Socket } from 'socket.io';
import { ConfigService } from '@nestjs/config';
import { JwtService } from '@nestjs/jwt';
import { PrismaService } from '../prisma/prisma.service';
import { GameService } from '../game/game.service';
import { RoomsService } from '../rooms/rooms.service';

import Redis from 'ioredis';
import { Inject, Logger } from '@nestjs/common';
import { REDIS_CLIENT } from '../redis/redis.module';
import { RoundOrchestrator } from './round.orchestrator';

interface AuthSocket extends Socket {
  userId: string;
  userRole: string;
  isBanned: boolean;
}

@WebSocketGateway({ cors: { origin: '*' }, namespace: '/' })
export class RealtimeGateway
  implements OnGatewayConnection, OnGatewayDisconnect
{
  @WebSocketServer()
  server: Server;

  /** roomId → RoundOrchestrator */
  private readonly logger = new Logger(RealtimeGateway.name);
  private orchestrators = new Map<string, RoundOrchestrator>();

  constructor(
    private readonly jwt: JwtService,
    private readonly config: ConfigService,
    private readonly prisma: PrismaService,
    private readonly gameService: GameService,
    private readonly roomsService: RoomsService,
    @Inject(REDIS_CLIENT) private readonly redis: Redis,
  ) {}

  // ── Connection lifecycle ───────────────────────────────────────────────────

  /**
   * Authenticates the handshake JWT, rejects invalid/banned users (Req 12.1).
   */
  async handleConnection(client: AuthSocket) {
    try {
      const token =
        (client.handshake.auth?.token as string) ||
        (client.handshake.headers?.authorization?.replace(
          'Bearer ',
          '',
        ) as string);

      if (!token) throw new Error('Missing token');

      const payload = await this.jwt.verifyAsync<{ sub: string; role: string }>(
        token,
        {
          secret: this.config.getOrThrow<string>('JWT_ACCESS_SECRET'),
        },
      );

      const user = await this.prisma.user.findUnique({
        where: { id: payload.sub },
      });
      if (!user || user.isBanned) throw new Error('Banned or invalid user');

      client.userId = payload.sub;
      client.userRole = payload.role;
      client.isBanned = false;
    } catch {
      client.emit('error', { message: 'Authentication failed' });
      client.disconnect(true);
    }
  }

  async handleDisconnect(client: AuthSocket) {
    if (!client.userId) return;

    // For each room the client was in, mark DISCONNECTED in Redis
    for (const roomId of client.rooms) {
      if (roomId === client.id) continue; // skip the default room
      await this._setPresence(roomId, client.userId, 'DISCONNECTED');

      // Broadcast updated player count after short grace period
      setTimeout(() => {
        void (async () => {
          const stillDisconnected = await this.redis.get(
            `presence:${roomId}:${client.userId}`,
          );
          if (stillDisconnected === 'DISCONNECTED') {
            await this.redis.del(`presence:${roomId}:${client.userId}`);
            const count = await this._getRoomPlayerCount(roomId);
            this.server
              .to(roomId)
              .emit('room:user_left', { playerCount: count });
          }
        })();
      }, 45_000); // 45s grace period (Req 6.5–6.7)
    }
  }

  // ── Room events ────────────────────────────────────────────────────────────

  /** Client joins a room (Req 6.1, 6.2). */
  @SubscribeMessage('room:join')
  async handleRoomJoin(
    @ConnectedSocket() client: AuthSocket,
    @MessageBody() data: { roomId: string },
  ) {
    const { roomId } = data;

    // Validate join (ban check, room active) (Req 6.4)
    try {
      await this.roomsService.validateJoin(roomId, client.userId);
    } catch (err) {
      throw new WsException(err instanceof Error ? err.message : String(err));
    }

    // Check if reconnecting within grace (Req 6.6)
    const presence = await this.redis.get(
      `presence:${roomId}:${client.userId}`,
    );

    await client.join(roomId);
    await this._setPresence(roomId, client.userId, 'CONNECTED');

    // Ensure orchestrator is running for this room
    this._ensureOrchestrator(roomId);

    // Send current round state to the joining player (Req 6.2)
    let currentRound: Awaited<
      ReturnType<typeof this.gameService.getCurrentRound>
    > | null = null;
    try {
      currentRound = await this.gameService.getCurrentRound(roomId);
    } catch {
      // No active round yet — orchestrator will create one shortly
    }

    const countdown = await this.redis.get(`room:${roomId}:countdown`);
    const playerCount = await this._getRoomPlayerCount(roomId);

    client.emit('room:joined', {
      roomId,
      currentRound,
      countdown: countdown ? parseInt(countdown) : null,
      playerCount,
      reconnected: presence === 'DISCONNECTED',
    });

    // Broadcast updated count to all (Req 6.1)
    this.server.to(roomId).emit('room:user_joined', { playerCount });
  }

  /** Client leaves a room (Req 6.3). */
  @SubscribeMessage('room:leave')
  async handleRoomLeave(
    @ConnectedSocket() client: AuthSocket,
    @MessageBody() data: { roomId: string },
  ) {
    const { roomId } = data;
    await client.leave(roomId);
    await this.redis.del(`presence:${roomId}:${client.userId}`);
    const count = await this._getRoomPlayerCount(roomId);
    this.server.to(roomId).emit('room:user_left', { playerCount: count });
  }

  // ── Bet event ──────────────────────────────────────────────────────────────

  /**
   * Places a bet via socket (Req 8.1, 8.9, 12.2).
   * Rate-limited: 10 bets / 10s per user (Req 19.2).
   */
  @SubscribeMessage('bet:place')
  async handleBetPlace(
    @ConnectedSocket() client: AuthSocket,
    @MessageBody() data: { roomId: string; gate: GateType; amount: number },
  ) {
    // Redis rate limit: 10 bets / 10s (Req 19.2)
    const rateLimitKey = `ratelimit:bet:${client.userId}`;
    const count = await this.redis.incr(rateLimitKey);
    if (count === 1) await this.redis.expire(rateLimitKey, 10);
    if (count > 10) {
      client.emit('bet:error', {
        reason: 'Rate limit exceeded: max 10 bets per 10 seconds',
      });
      return;
    }

    try {
      const { bet, newBalance } = await this.gameService.placeBet(
        client.userId,
        data.roomId,
        data.gate,
        data.amount,
      );

      // Acknowledge to bettor (Req 8.9)
      client.emit('bet:placed', {
        betId: bet.id,
        gate: bet.gate,
        amount: bet.amount,
      });
      client.emit('wallet:updated', { balance: newBalance });

      // Broadcast to room (without amount detail) (Req 8.9)
      this.server.to(data.roomId).emit('bet:placed', {
        betId: bet.id,
        gate: bet.gate,
        username: client.handshake.auth?.username as string | undefined,
      });
    } catch (err) {
      client.emit('bet:error', {
        reason: err instanceof Error ? err.message : String(err),
      });
    }
  }

  // ── Orchestrator management ────────────────────────────────────────────────

  private _ensureOrchestrator(roomId: string) {
    if (!this.orchestrators.has(roomId)) {
      const orchestrator = new RoundOrchestrator(
        roomId,
        this.gameService,
        this.redis,
        this.server,
      );
      this.orchestrators.set(roomId, orchestrator);
      orchestrator.start();
    }
  }

  // ── Presence helpers ───────────────────────────────────────────────────────

  private async _setPresence(roomId: string, userId: string, status: string) {
    await this.redis.set(`presence:${roomId}:${userId}`, status, 'EX', 60);
  }

  private async _getRoomPlayerCount(roomId: string): Promise<number> {
    const sockets = await (this.server
      .in(roomId)
      .fetchSockets() as unknown as Promise<unknown[]>);
    return sockets.length;
  }
}
