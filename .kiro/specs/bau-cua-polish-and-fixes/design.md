# Design Document

## Overview

This design specifies a polish-and-fixes enhancement layered onto the **existing** Bầu Cua Online product. It does not redesign the game; it surgically modifies a small set of existing backend services and Android client components to satisfy the 13 requirements in `requirements.md`.

The work splits cleanly into two tracks that can proceed in parallel:

- **Backend track (NestJS)** — four defect fixes plus performance instrumentation: a single source of truth for room player counts (Req 8), an atomic bet-to-transaction linkage (Req 9), batched round settlement (Req 10), production-restricted CORS/Socket.io origins (Req 11), and broadcast/bet latency instrumentation (Req 12). These reuse the existing `WalletService` optimistic-locking ledger, `RoundOrchestrator`, and Redis presence keys.
- **Client track (Jetpack Compose)** — UI/UX smoothness: session-aware Splash (Req 1), a `GameUiState` model with Loading/Error/Ready + retry (Req 2), a drift-free monotonic countdown (Req 3), screen/round-state transition animations (Req 4), dice roll/reveal animation (Req 5), chip and balance animations (Req 6), and Settings-gated haptic/sound feedback (Req 7).

The base spec's `tasks.md` is reconciled with reality as a documentation pass (Req 13).

The deposit/PayOS module is **out of scope** and untouched (see requirements Assumptions #1).

### Design Goals and Constraints

- Reuse existing patterns: `WalletService.$transaction` + optimistic-lock retry, Redis presence keys `presence:{roomId}:{userId}`, `RoundOrchestrator` durations, Compose `NavHost` transitions, Hilt DI, DataStore.
- No schema migrations are required. All fixes operate on existing Prisma models. (The `WalletTransaction.referenceId` field already exists; only the write path changes.)
- No change to game rules, payout formula, or round timing.
- Backward compatible socket event contract: existing events (`round:state`, `round:countdown`, `round:result`, `round:cancelled`, `wallet:updated`, `bet:placed`, `room:joined`, `room:user_joined`, `room:user_left`) keep their shapes; the countdown payload already carries `remainingMs`, which the client will use for reconciliation.

## Architecture

```mermaid
graph TD
    subgraph Client[Android Client]
        Splash[SplashViewModel] -->|session decision| Nav[AppNavGraph]
        GameVM[GameViewModel] -->|GameUiState| GameScreen
        GameScreen --> Countdown[CountdownController]
        GameScreen --> Anim[Dice/Chip/Balance animations]
        GameScreen --> FX[FeedbackController haptic+sound]
        FX --> Prefs[(DataStore settings)]
        Splash --> Prefs
        GameVM --> Socket[SocketManager flows]
    end

    subgraph Server[NestJS Backend]
        Gateway[RealtimeGateway] --> Presence[PresenceService]
        Rooms[RoomsService] --> Presence
        Gateway --> Orchestrator[RoundOrchestrator]
        Orchestrator --> GameSvc[GameService]
        GameSvc --> Wallet[WalletService]
        GameSvc --> DB[(PostgreSQL via Prisma)]
        Presence --> Redis[(Redis)]
        Main[main.ts + Gateway CORS] --> Cfg[ConfigService env CORS_ORIGINS/NODE_ENV]
    end

    Socket <-->|Socket.io| Gateway
```

## Components and Interfaces

This section details each modified or new component. Backend components first, then client components.

### 1. PresenceService — single source of truth for player count (Req 8)

**Problem.** `RoomsService.listRooms()` derives player count from Redis presence keys filtered to `CONNECTED`, while `RealtimeGateway._getRoomPlayerCount()` derives it from live socket count via `server.in(roomId).fetchSockets()`. The two diverge (e.g., during the 45s disconnect grace window).

**Solution.** Introduce a small `PresenceService` (in `src/realtime/` or a shared `src/presence/`) that owns all presence reads/writes and is the only place `Player_Count` is computed.

```ts
@Injectable()
export class PresenceService {
  constructor(@Inject(REDIS_CLIENT) private readonly redis: Redis) {}

  async setStatus(
    roomId: string,
    userId: string,
    status: "CONNECTED" | "DISCONNECTED",
    ttlSec = 60,
  ): Promise<void>;
  async clear(roomId: string, userId: string): Promise<void>;
  async getStatus(roomId: string, userId: string): Promise<string | null>;

  /** The ONLY way Player_Count is computed (Req 8.1, 8.6). */
  async getPlayerCount(roomId: string): Promise<number>; // counts CONNECTED only, never < 0
}
```

- `getPlayerCount` scans `presence:{roomId}:*`, `mget`s values, counts `=== 'CONNECTED'`. Returns `Math.max(0, count)`.
- `RoomsService.listRooms()` calls `presence.getPlayerCount(r.id)` instead of inlining the Redis logic.
- `RealtimeGateway` replaces `_getRoomPlayerCount()` and all `_setPresence`/`redis.get/del` presence calls with `PresenceService`. Join/leave/grace-expiry all broadcast `presence.getPlayerCount(roomId)` (Req 8.3–8.5) within the 500 ms budget (just an in-process Redis call).
- Req 8.7: if Redis is unavailable, `getPlayerCount` propagates the error (no socket-count fallback). Callers surface it; the room-list endpoint returns 5xx rather than a wrong number.

> Note: production should migrate `redis.keys` to a `SCAN`-based helper inside `PresenceService` to avoid blocking Redis under load; the method signature stays the same.

### 2. Atomic bet-to-transaction linkage (Req 9)

**Problem.** `GameService.placeBet` debits the wallet (which creates the `BET_DEBIT` transaction with `referenceId: null`), then creates the `Bet`, then runs `walletTransaction.updateMany({ where: { referenceId: null, type: BET_DEBIT, userId } })`. Under rapid concurrent bets this `updateMany` can match more than one row, mislinking transactions.

**Solution.** Make bet creation and the debit one atomic transaction, with the `Bet.id` known before the `WalletTransaction` is written. Two viable approaches; this design chooses **A**:

- **Approach A (chosen): create the Bet first inside a single `$transaction`, then debit with the bet id as `referenceId`.** Refactor `WalletService.debit` to accept an optional `tx` (existing-transaction) parameter following the `createWalletForNewUser(tx, ...)` precedent, plus an explicit `referenceId`. `placeBet` wraps both in one `prisma.$transaction`:

```ts
async placeBet(userId, roomId, gate, amount) {
  // validations (room limits, ban, BETTING round) unchanged ...
  return this.prisma.$transaction(async (tx) => {
    const bet = await tx.bet.create({ data: { userId, roundId: round.id, gate, amount, status: PENDING } });
    const newBalance = await this.wallet.debitTx(tx, {
      userId, amount,
      referenceType: ReferenceType.BET,
      referenceId: bet.id,           // exact linkage (Req 9.2)
      description: `Bet on ${gate} in round ${round.id}`,
    });
    return { bet, newBalance };
  });
  // optimistic-lock retry wraps the whole $transaction (Req 9.1, 9.5)
}
```

- `debitTx(tx, opts)` performs the version-checked balance read/update + `walletTransaction.create({ referenceId: opts.referenceId })` against the passed `tx`. The public `debit(opts)` keeps its current signature by opening its own `$transaction` and delegating to `debitTx`.
- The `updateMany` reference-patching block is **deleted**.
- Result: exactly one `BET_DEBIT` per accepted bet, `referenceId` = that bet's id, committed atomically; on failure both roll back and balance is unchanged (Req 9.1–9.5).

### 3. Batched round settlement (Req 10)

**Problem.** `settleRound` loops over settlements calling `tx.wallet.findUniqueOrThrow({ where: { userId } })` once per winner, and again per loser to fetch balances — O(participants) sequential round-trips inside the transaction.

**Solution.** Inside the existing `$transaction`, fetch all participant wallets once and compute in memory:

```ts
const userIds = [...userAggregates.keys()];
const wallets = await tx.wallet.findMany({
  where: { userId: { in: userIds } },
}); // one query (Req 10.1)
const balanceByUser = new Map(wallets.map((w) => [w.userId, w.balance]));
const versionByUser = new Map(wallets.map((w) => [w.userId, w.version]));

for (const s of settlements) {
  if (s.won) {
    const before = balanceByUser.get(s.userId)!;
    const after = before + s.payout;
    await tx.wallet.update({
      where: { userId: s.userId, version: versionByUser.get(s.userId)! },
      data: { balance: after, version: { increment: 1 } },
    });
    await tx.walletTransaction.create({
      /* PAYOUT_CREDIT, referenceId: s.betId */
    });
    balanceByUser.set(s.userId, after);
    versionByUser.set(
      s.userId,
      after === before
        ? versionByUser.get(s.userId)!
        : versionByUser.get(s.userId)! + 1,
    );
    finalBalances.set(s.userId, after);
  }
  await tx.bet.update({
    /* status WON/LOST, payout, profit, settledAt */
  });
}
for (const uid of userIds)
  if (!finalBalances.has(uid)) finalBalances.set(uid, balanceByUser.get(uid)!);
// GameHistory create-many + round → RESULT unchanged
```

- Because settlement runs in one serializable transaction with no concurrent writers to these wallets (round bets are PENDING and locked), reads are consistent; per-user version is tracked in memory so updates still match (Req 10.3). The whole settlement is atomic and rolls back on failure preserving pre-settlement balances (Req 10.4).
- The result is provably identical to the sequential version because the per-bet credit math is unchanged and applied in the same order (Req 10.5).
- `GameHistory` rows are written with `createMany` to cut round-trips further.
- Target: ≤ 1000 ms for 100 participants (Req 10.2), verified by an integration timing test.

### 4. Production-restricted CORS and Socket.io origin (Req 11)

**Problem.** `main.ts` calls bare `app.enableCors()` (reflects any origin); the gateway uses `cors: { origin: '*' }`.

**Solution.**

- Add to `env.validation.ts`: `CORS_ORIGINS: Joi.string().default('')` (comma-separated allowlist). `NODE_ENV` already exists.
- Add a tiny helper `buildCorsOptions(config)` returning an origin function:
  - When `NODE_ENV !== 'production'`: allow all (dev convenience).
  - When `NODE_ENV === 'production'`: parse `CORS_ORIGINS` into an array; allow an origin only on exact match; reject otherwise. If the list is empty/unset → reject all cross-origin (fail-closed, Req 11.6).
- `main.ts`: `app.enableCors(buildCorsOptions(config))`.
- Gateway: replace the static decorator origin with a runtime CORS config. Since `@WebSocketGateway` decorator options are static, apply the origin function via the Socket.io server options — either by reading config in `afterInit`/server adapter or by a custom `IoAdapter` that injects `cors` from `ConfigService`. Design chooses a **custom `IoAdapter`** (`src/realtime/cors-io.adapter.ts`) constructed with `ConfigService` and passed in `main.ts` via `app.useWebSocketAdapter(...)`, so HTTP and WS share `buildCorsOptions`.
- Rejected origins: HTTP returns a CORS failure with no application data (Req 11.4); WS connection is refused before session establishment (Req 11.5).

### 5. Realtime performance instrumentation (Req 12)

- Wrap the `RoundOrchestrator._broadcast` for `round:state` and `round:result` with a timing measure (`process.hrtime.bigint()` at state-commit vs. emit). Log a `performance-threshold-exceeded` warning with `{ roomId, roundId, elapsedMs }` when > 1000 ms (Req 12.4).
- `handleBetPlace` records elapsed from receipt to response emit; emit a debug metric. The batched settlement and atomic bet already reduce per-op latency to meet the 300 ms p95 / 500 ms broadcast budgets (Req 12.1–12.3).
- These are observability hooks; a load test (task phase) validates the percentile targets.

## Client Components and Changes (continued)

### 6. Session-aware Splash (Req 1)

**Current.** `SplashViewModel` waits 1500 ms then routes to Home if any access token string exists, else Login.

**New.** Decision logic with expiry + refresh, bounded to 3 s total:

```kotlin
sealed interface SplashState { object Loading; object NavigateToHome; object NavigateToLogin }

// decide():
val access = prefs.accessToken.first()
when {
  access == null -> NavigateToLogin                       // Req 1.2
  !isExpired(access) -> NavigateToHome                    // Req 1.1
  else -> {
    val refresh = prefs.refreshToken.first()
    if (refresh == null || isExpired(refresh)) loginWithNotice()  // Req 1.5
    else withTimeoutOrNull(3000) { authRepo.refresh(refresh) }    // Req 1.3
           ?.let { prefs.saveTokens(it.access, it.refresh); NavigateToHome }  // Req 1.4
           ?: loginWithNotice()                                  // Req 1.5 (error/timeout)
  }
}
```

- `isExpired(token)`: decode the JWT payload `exp` claim (base64 of the middle segment) and compare to device time. No signature check needed client-side; the server is authoritative.
- A hard `withTimeout(3000)` around the whole `decide()` falls back to Login on overrun (Req 1.6, 1.7). The artificial 1500 ms logo delay is removed or folded into the budget.
- `loginWithNotice()` clears partial session state and sets a flag the Login screen reads to show a "please sign in again" message (Req 1.5).
- `AppNavGraph` Splash composable observes `SplashState` and navigates accordingly (replacing the hardcoded Login navigation).

### 7. GameUiState: Loading / Ready / Error + retry (Req 2)

```kotlin
sealed interface GameUiState {
  object Loading : GameUiState
  data class Ready(val board: BoardState, val round: RoundState, val balance: Long, ...) : GameUiState
  data class Error(val message: String) : GameUiState
}
```

- `GameViewModel` exposes `StateFlow<GameUiState>`. On entry it concurrently loads required data (current round via socket `room:joined`, wallet balance, room/bet-table config) with a 10 s timeout.
- All-success → `Ready`; any failure/timeout → `Error(message)` (Req 2.3). `GameScreen` renders only `Loading`/`Error` chrome in those states and never the bet table/countdown/balance (Req 2.1, 2.3).
- `Error` shows a retry button → `retry()` re-runs the load and returns to `Loading` (Req 2.4); repeated failure returns to `Error` (Req 2.5).

### 8. Drift-free countdown (Req 3)

A `CountdownController` (plain class held by `GameViewModel`) keeps:

- `anchorElapsed = SystemClock.elapsedRealtime()` (monotonic) and `anchorRemainingMs` captured whenever a server `round:state` or `round:countdown` arrives.
- A 250 ms UI ticker computes `displayed = max(0, anchorRemainingMs - (elapsedRealtime() - anchorElapsed))`, clamped to ≥ 0 (Req 3.1, 3.2, 3.5).
- On each authoritative `round:countdown { remainingMs }`, re-anchor; if the locally displayed value is ahead of the server by > 1 s, snap down to the server value (Req 3.3, 3.6).
- On `round:state` (new phase) reset the anchor to that phase's duration from the payload (Req 3.4). Monotonic non-increasing within a phase is guaranteed by deriving from `elapsedRealtime()` deltas.

### 9. Transition, dice, chip, and balance animations (Req 4, 5, 6)

- **Screen transitions (Req 4.1, 4.4):** `AppNavGraph` already uses `fadeIn/slideInHorizontally` ~280/200 ms — within the 150–400 ms bound. Ensure all `composable(...)` entries inherit the NavHost-level transitions; navigation triggered mid-animation interrupts and proceeds (NavController default).
- **Round-state indicator (Req 4.2):** wrap the phase label/badge in `AnimatedContent` with a 150–400 ms `tween`.
- **Input responsiveness (Req 4.3):** animations run on the Compose animation clock off the input path; bet taps remain enabled during animations (no blocking overlays except the LOCKED/ROLLING phases where betting is server-rejected anyway).
- **Dice (Req 5):** during ROLLING show a looping dice animation (Lottie `lottie-compose` is already a dependency, or a `rememberInfiniteTransition` shuffle of the six gate symbols) for the full 3 s. On `round:result`, run a reveal animation (begin < 200 ms, complete < 1500 ms) that lands on the exact server `dice` array (Req 5.1–5.3). RESULT shows dice + net win/loss for 5 s (Req 5.4). `round:cancelled` stops the dice animation and shows a cancelled+refunded notice (Req 5.5).
- **Chip (Req 6.1, 6.3):** on accepted `bet:placed`, animate a chip to the targeted gate (≤ 500 ms) then show the accumulated bet amount on that gate. Optimistic chips are placed on tap and reverted on `bet:error`.
- **Balance (Req 6.2):** `animateIntAsState`/value animation interpolates the displayed balance from old → new over ≤ 800 ms, ending on the exact server value. On `bet:error`, restore to the server balance and show the rejection reason (Req 6.4).

### 10. Settings-gated haptic and sound (Req 7)

**Gap found:** `PreferencesStore` currently stores only tokens + user info. This design **adds** sound/vibration preferences:

```kotlin
val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")   // default true
val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled") // default true
val soundEnabled: Flow<Boolean>; val vibrationEnabled: Flow<Boolean>
suspend fun setSound(enabled); suspend fun setVibration(enabled)
```

- A `FeedbackController` (Hilt-provided, app-scoped) wraps a `SoundPool` (bet/win/lose clips) and the system `Vibrator`/Compose `HapticFeedback`. It reads the latest setting values.
- On bet placed / win / lose it plays the matching sound within ~150 ms when sound is enabled, suppresses otherwise (Req 7.1–7.3). On bet placed / result revealed it vibrates when enabled, suppresses otherwise (Req 7.4, 7.5). Overlapping events each trigger via independent `SoundPool` streams (Req 7.2).
- If the device lacks a vibrator (`Vibrator.hasVibrator() == false`), haptics are silently skipped without error (Req 7.6). Setting changes apply to the next event because the controller reads current state per event (Req 7.7).
- The Settings/Profile screen toggles write through `PreferencesStore`.

## Data Models

No Prisma schema changes. Existing models used as-is: `Wallet` (+`version`), `WalletTransaction` (`referenceType`, `referenceId`), `Bet`, `GameRound`, `GameHistory`. Redis keys unchanged: `presence:{roomId}:{userId}`, `room:{roomId}:countdown`, `room:{roomId}:state`, `room:{roomId}:currentRound`, `ratelimit:bet:{userId}`.

New env var: `CORS_ORIGINS` (comma-separated). No client persistence schema change beyond two new DataStore boolean keys.

## Error Handling

- **placeBet (Req 9.5):** `$transaction` failure → rollback, no balance change, no orphan transaction; surfaced as `bet:error` to the client.
- **settleRound (Req 10.4):** `$transaction` failure → rollback to pre-settlement balances; orchestrator already routes settlement failure to `cancelAndRefund` + `round:cancelled`.
- **Presence (Req 8.7):** Redis error in `getPlayerCount` propagates (no fallback); room-list endpoint returns an error.
- **CORS (Req 11):** fail-closed in production when allowlist empty/unset.
- **Splash (Req 1.5):** refresh error/timeout → Login with re-auth notice, no partial session.
- **Countdown (Req 3.5):** clamp to 0, never negative.
- **Haptics (Req 7.6):** unsupported hardware → silent no-op.

## Correctness Properties

The following properties are the testable invariants this enhancement must preserve or establish:

### Property 1: Bet-to-Transaction Linkage (Req 9)

After N rapid concurrent `placeBet` calls for one user, each resulting `Bet` has exactly one `BET_DEBIT` `WalletTransaction` with `referenceId == bet.id`; no nulls, no cross-links.
**Validates: Requirements 9.1, 9.2, 9.3, 9.4**

### Property 2: Ledger Consistency (existing invariant)

`sum(transactions.amount) == wallet.balance` still holds after the refactor.
**Validates: Requirements 9.5**

### Property 3: Settlement Equivalence (Req 10.5)

For randomized bet sets + dice, batched `settleRound` yields the same final balances, payouts, and `GameHistory` as a reference sequential implementation.
**Validates: Requirements 10.5**

### Property 4: Settlement Timing (Req 10.2)

100-participant settlement completes within 1000 ms.
**Validates: Requirements 10.1, 10.2, 10.3, 10.4**

### Property 5: Player-Count Single Source (Req 8)

For the same presence state, `RoomsService` list count == `PresenceService.getPlayerCount` == the value broadcast by the gateway.
**Validates: Requirements 8.1, 8.2, 8.6**

### Property 6: CORS Fail-Closed (Req 11.4–11.6)

In `NODE_ENV=production`, requests/connections from non-allowlisted origins are rejected; an empty allowlist rejects all cross-origin access.
**Validates: Requirements 11.1, 11.2, 11.4, 11.5, 11.6**

### Property 7: Countdown Monotonicity (Req 3)

Within a phase the displayed remaining time is non-increasing and never negative; reconciliation keeps it within 1 s of the server.
**Validates: Requirements 3.2, 3.3, 3.5, 3.6**

## Testing Strategy

Backend (Jest unit + integration, extending existing `wallet.service.spec.ts`, `game.engine.spec.ts`):

- **P-Linkage (Req 9):** N rapid concurrent `placeBet` calls → assert one `BET_DEBIT` per bet, `referenceId == bet.id`, no nulls/cross-links.
- **P-Ledger:** re-assert `sum(transactions.amount) == balance` after the refactor.
- **P-Settlement-Equivalence (Req 10.5):** randomized bets + dice → batched vs. reference sequential produce identical balances/payouts/history.
- **P-Settlement-Timing (Req 10.2):** 100-participant settlement < 1000 ms.
- **P-PlayerCount-Single-Source (Req 8):** same presence state → list count == `getPlayerCount` == gateway broadcast.
- **P-CORS-Fail-Closed (Req 11.4–11.6):** production rejects non-allowlisted origins and empty allowlist.

Client (instrumented/unit tests where feasible, plus manual UX verification):

- **Splash decision matrix (Req 1):** valid token→Home; none→Login; expired+valid refresh→Home; refresh fail/timeout→Login; >3 s→Login. `isExpired` unit-tested with crafted `exp`.
- **GameUiState (Req 2):** load success→Ready; any failure/timeout→Error; retry→Loading→(Ready|Error).
- **Countdown (Req 3):** monotonic non-increasing within a phase; reconciliation snaps to within 1 s; never negative — unit-testable on `CountdownController` with a fake clock.
- **Feedback gating (Req 7):** controller honors enabled/disabled flags and unsupported-hardware no-op.

Animation timing requirements (Req 4, 5, 6) are verified by code review of `tween`/duration constants plus manual smoothness checks on device.

## Documentation Reconciliation (Req 13)

A final pass updates `.kiro/specs/bau-cua-online-game/tasks.md`: mark every checklist item whose full behavior exists in `server/`/`app/` as completed; mark partially/absent items as not completed with an annotation. This is a documentation edit, not a code change.

## Out of Scope

- The `deposit/` PayOS real-money module (requirements Assumptions #1) — left entirely unchanged pending product-owner decision.
- New gameplay features, payout/timing changes, and the admin web console.
