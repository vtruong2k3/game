/**
 * Round Orchestrator — drives the round lifecycle for one room.
 *
 * State machine: BETTING(15s) → LOCKED(2s) → ROLLING(3s) → RESULT(5s) → new round
 * On any failure: CANCELLED → refunds → new round after 3s delay.
 *
 * Requirements: 7.1–7.8, 9.1–9.6, 22.1
 */
import { Logger } from '@nestjs/common';
import { RoundState } from '@prisma/client';
import { Server } from 'socket.io';
import Redis from 'ioredis';
import { GameService } from '../game/game.service';

const DURATIONS = {
  BETTING: 15_000,
  LOCKED: 2_000,
  ROLLING: 3_000,
  RESULT: 5_000,
  CANCEL_DELAY: 3_000,
};

export class RoundOrchestrator {
  private readonly logger: Logger;
  private currentRoundId: string | null = null;
  private running = false;

  constructor(
    private readonly roomId: string,
    private readonly gameService: GameService,
    private readonly redis: Redis,
    private readonly server: Server,
  ) {
    this.logger = new Logger(`RoundOrchestrator[${roomId}]`);
  }

  start() {
    if (this.running) return;
    this.running = true;
    this.logger.log('Starting round loop');
    void this._loop();
  }

  stop() {
    this.running = false;
  }

  private async _loop() {
    while (this.running) {
      try {
        await this._runRound();
      } catch (err) {
        this.logger.error('Round loop error', err);
        await this._sleep(DURATIONS.CANCEL_DELAY);
      }
    }
  }

  private async _runRound() {
    // ── Create round (BETTING) ─────────────────────────────────────────────
    const round = await this.gameService.createNewRound(this.roomId);
    this.currentRoundId = round.id;

    this._broadcast('round:state', {
      roundId: round.id,
      state: RoundState.BETTING,
      countdown: DURATIONS.BETTING,
    });
    await this._cacheState(round.id, RoundState.BETTING, DURATIONS.BETTING);

    await this._countdown(round.id, DURATIONS.BETTING);

    // ── LOCKED ─────────────────────────────────────────────────────────────
    await this.gameService.lockRound(round.id);
    this._broadcast('round:state', {
      roundId: round.id,
      state: RoundState.LOCKED,
      countdown: DURATIONS.LOCKED,
    });
    await this._cacheState(round.id, RoundState.LOCKED, DURATIONS.LOCKED);
    await this._sleep(DURATIONS.LOCKED);

    // ── ROLLING → dice generation ──────────────────────────────────────────
    let dice: { dice1: string; dice2: string; dice3: string };
    try {
      dice = await this.gameService.rollAndPersistDice(round.id);
    } catch (err) {
      this.logger.error('Dice generation failed — cancelling round', err);
      await this._cancelRound(
        round.id,
        err instanceof Error ? err.message : 'Dice generation failed',
      );
      return;
    }

    this._broadcast('round:state', {
      roundId: round.id,
      state: RoundState.ROLLING,
      countdown: DURATIONS.ROLLING,
    });
    await this._sleep(DURATIONS.ROLLING);

    // ── RESULT → settle ────────────────────────────────────────────────────
    try {
      const finalBalances = await this.gameService.settleRound(round.id);

      this._broadcast('round:result', {
        roundId: round.id,
        dice: [dice.dice1, dice.dice2, dice.dice3],
      });

      // Emit wallet:updated to each affected player (Req 10.5)
      for (const [userId, balance] of finalBalances) {
        const sockets = await this.server.in(this.roomId).fetchSockets();
        for (const sock of sockets) {
          if ((sock as unknown as { userId: string }).userId === userId) {
            sock.emit('wallet:updated', { balance });
          }
        }
      }
    } catch (err) {
      this.logger.error('Settlement failed — cancelling round', err);
      await this._cancelRound(
        round.id,
        err instanceof Error ? err.message : 'Settlement failed',
      );
      return;
    }

    await this._cacheState(round.id, RoundState.RESULT, DURATIONS.RESULT);
    await this._sleep(DURATIONS.RESULT);
  }

  private async _cancelRound(roundId: string, reason: string) {
    try {
      await this.gameService.cancelAndRefund(roundId, reason);
    } catch (err) {
      this.logger.error('Failed to cancel+refund round', err);
    }
    this._broadcast('round:cancelled', { roundId, reason });
    await this._sleep(DURATIONS.CANCEL_DELAY);
  }

  /** Emits countdown ticks every second during a phase (Req 7.7, 22.1). */
  private async _countdown(roundId: string, durationMs: number) {
    const startedAt = Date.now();
    while (true) {
      const elapsed = Date.now() - startedAt;
      const remainingMs = durationMs - elapsed;
      if (remainingMs <= 0) break;
      this._broadcast('round:countdown', { roundId, remainingMs });
      await this.redis.set(
        `room:${this.roomId}:countdown`,
        String(Math.round(remainingMs)),
        'EX',
        30,
      );
      await this._sleep(Math.min(1000, remainingMs));
    }
  }

  private async _cacheState(
    roundId: string,
    state: RoundState,
    countdownMs: number,
  ) {
    await this.redis.set(
      `room:${this.roomId}:currentRound`,
      roundId,
      'EX',
      120,
    );
    await this.redis.set(`room:${this.roomId}:state`, state, 'EX', 120);
    await this.redis.set(
      `room:${this.roomId}:countdown`,
      String(countdownMs),
      'EX',
      30,
    );
  }

  private _broadcast(event: string, payload: object) {
    this.server.to(this.roomId).emit(event, payload);
  }

  private _sleep(ms: number): Promise<void> {
    return new Promise((resolve) => setTimeout(resolve, ms));
  }
}
