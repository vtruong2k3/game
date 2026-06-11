# Implementation Plan

## Overview

This plan implements the polish-and-fixes enhancement defined in `requirements.md` and `design.md`. Work is grounded in the existing `server/` (NestJS) and `app/` (Android Compose) code and split into a backend track (defect fixes + perf) and a client track (UI/UX smoothness), which can proceed in parallel. Backend ledger/settlement tasks are test-first because they map to Correctness Properties 1–6. The deposit/PayOS module is out of scope.

## Tasks

### Backend Track

- [ ] 1. Introduce PresenceService as the single source for player count
  - [ ] 1.1 Create `PresenceService` (`server/src/realtime/presence.service.ts` or a `presence/` module) with `setStatus`, `clear`, `getStatus`, and `getPlayerCount(roomId)` that counts only `CONNECTED` presence keys and never returns below zero; provide it through a module and export it
    - _Requirements: 8.1, 8.4, 8.6_
  - [ ] 1.2 Refactor `RoomsService.listRooms()` to compute player count via `PresenceService.getPlayerCount` instead of inlining Redis `keys`/`mget`
    - _Requirements: 8.1, 8.2_
  - [ ] 1.3 Refactor `RealtimeGateway` to use `PresenceService` for all presence writes and to replace `_getRoomPlayerCount()` with `PresenceService.getPlayerCount`; broadcast the recomputed count on join, leave, and grace-period expiry within 500 ms
    - _Requirements: 8.2, 8.3, 8.4, 8.5_
  - [ ] 1.4 Make `getPlayerCount` propagate a Redis error (no socket-count fallback) and ensure the room-list path surfaces it
    - _Requirements: 8.7_
  - [ ] 1.5 Write unit/integration tests asserting Property 5: list count == `getPlayerCount` == gateway-broadcast count for the same presence state, and CONNECTED-only counting
    - _Requirements: 8.1, 8.2, 8.6_

- [ ] 2. Fix atomic bet-to-transaction linkage in placeBet
  - [ ] 2.1 Add `debitTx(tx, opts)` to `WalletService` that performs the version-checked balance update and writes the `BET_DEBIT` `WalletTransaction` with an explicit `referenceId`, against a passed Prisma transaction; keep public `debit(opts)` delegating to it inside its own `$transaction`
    - _Requirements: 9.1, 9.2_
  - [ ] 2.2 Refactor `GameService.placeBet` to create the `Bet` and call `debitTx` within a single `prisma.$transaction` (wrapped by optimistic-lock retry), passing `referenceId = bet.id`; delete the `walletTransaction.updateMany` reference-patching block
    - _Requirements: 9.1, 9.2, 9.3, 9.4_
  - [ ] 2.3 Ensure transaction failure rolls back both records, leaves balance unchanged, persists no orphan `BET_DEBIT`, and surfaces an error
    - _Requirements: 9.5_
  - [ ] 2.4 Write tests for Property 1 (N rapid concurrent bets → one `BET_DEBIT` per bet with `referenceId == bet.id`, no nulls/cross-links) and re-assert Property 2 ledger consistency
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5_

- [ ] 3. Batch round settlement for efficiency
  - [ ] 3.1 Refactor `GameService.settleRound` to fetch all participant wallets with a single `findMany({ where: { userId: { in: [...] } } })` and compute balances/versions in memory, applying version-checked updates and `PAYOUT_CREDIT` transactions within the existing single `$transaction`; switch `GameHistory` writes to `createMany`
    - _Requirements: 10.1, 10.3_
  - [ ] 3.2 Preserve atomic rollback so a failed settlement leaves all participant balances at their pre-settlement values
    - _Requirements: 10.4_
  - [ ] 3.3 Write a property test for Property 3 (batched result identical to a reference sequential settlement over randomized bets/dice) and a timing test for Property 4 (100 participants < 1000 ms)
    - _Requirements: 10.2, 10.5_

- [ ] 4. Restrict CORS and Socket.io origins in production
  - [ ] 4.1 Add `CORS_ORIGINS` (comma-separated) to `server/src/config/env.validation.ts` and `.env.example`; add a `buildCorsOptions(config)` helper that allows all in non-production and exact-matches the allowlist in production (fail-closed when empty)
    - _Requirements: 11.1, 11.3, 11.6_
  - [ ] 4.2 Apply `buildCorsOptions` to HTTP via `app.enableCors(...)` in `main.ts`
    - _Requirements: 11.1, 11.4_
  - [ ] 4.3 Add a custom `IoAdapter` (`server/src/realtime/cors-io.adapter.ts`) constructed with `ConfigService` that injects the same CORS options into the Socket.io server, and register it via `app.useWebSocketAdapter(...)`
    - _Requirements: 11.2, 11.5_
  - [ ] 4.4 Write tests asserting Property 6: in production, non-allowlisted HTTP/WS origins are rejected and an empty allowlist rejects all
    - _Requirements: 11.1, 11.2, 11.4, 11.5, 11.6_

- [ ] 5. Add realtime performance instrumentation
  - Instrument `RoundOrchestrator` broadcasts (`round:state`, `round:result`) and `RealtimeGateway.handleBetPlace` with elapsed-time measurement; log a `performance-threshold-exceeded` warning with `{ roomId, roundId, elapsedMs }` when a broadcast exceeds 1000 ms
  - _Requirements: 12.1, 12.2, 12.3, 12.4_

### Client Track

- [ ] 6. Implement session-aware Splash navigation
  - [ ] 6.1 Add a JWT `isExpired(token)` helper that decodes the `exp` claim and compares to device time
    - _Requirements: 1.1_
  - [ ] 6.2 Rewrite `SplashViewModel.checkAuthStatus` to the decision matrix: valid access → Home; none → Login; expired access + valid refresh → attempt refresh (≤ 3 s) → Home on success; refresh missing/expired/error/timeout → Login with a re-auth notice and cleared session; wrap the whole decision in a 3 s timeout falling back to Login
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7_
  - [ ] 6.3 Update the `AppNavGraph` Splash composable to navigate per `SplashState` (remove the hardcoded Login navigation) and surface the re-auth notice on Login
    - _Requirements: 1.4, 1.5_
  - [ ] 6.4 Write unit tests for the Splash decision matrix and `isExpired`
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7_

- [ ] 7. Model Game screen Loading/Ready/Error state with retry
  - [ ] 7.1 Add a `GameUiState` sealed interface (Loading/Ready/Error) to `GameViewModel`; load required data (current round, wallet balance, room/bet-table config) with a 10 s timeout, emitting Ready on full success and Error on any failure/timeout
    - _Requirements: 2.1, 2.2, 2.3_
  - [ ] 7.2 Update `GameScreen` to render only Loading/Error chrome in those states (no bet table/countdown/balance) and an Error state with a retry control and error indication; wire `retry()` to re-load and return to Loading, returning to Error on repeated failure
    - _Requirements: 2.1, 2.3, 2.4, 2.5_

- [ ] 8. Implement drift-free countdown
  - [ ] 8.1 Add a `CountdownController` using `SystemClock.elapsedRealtime()` anchoring; expose a displayed-remaining value updated at least once per second (250 ms ticker), clamped to ≥ 0, reset on `round:state`, and reconciled/snapped-down on `round:countdown`
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6_
  - [ ] 8.2 Wire `GameViewModel`/`GameScreen` to the controller from the existing socket round/countdown flows
    - _Requirements: 3.1, 3.4_
  - [ ] 8.3 Write unit tests for Property 7 (monotonic non-increasing within a phase, never negative, reconciliation within 1 s) using a fake clock
    - _Requirements: 3.2, 3.3, 3.5, 3.6_

- [ ] 9. Add screen and round-state transition animations
  - Confirm/adjust `AppNavGraph` NavHost transitions to the 150–400 ms range and ensure all destinations inherit them; wrap the round-state indicator in `AnimatedContent` (150–400 ms tween); keep bet input enabled during animations and allow mid-animation navigation interruption
  - _Requirements: 4.1, 4.2, 4.3, 4.4_

- [ ] 10. Implement dice roll and result reveal animation
  - Show a looping dice animation for the full ROLLING duration; on `round:result`, run a reveal animation (begin < 200 ms, complete < 1500 ms) landing on the exact server dice; display dice + net win/loss for the RESULT duration; on `round:cancelled`, stop the animation and show a cancelled+refunded notice
  - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5_

- [ ] 11. Implement chip and balance animations
  - Animate an optimistic chip to the targeted gate on tap (≤ 500 ms) and show the accumulated bet amount on accepted `bet:placed`; animate the displayed balance from old → new over ≤ 800 ms ending on the exact server value; on `bet:error`, remove the optimistic chip, restore the server balance, and show the rejection reason
  - _Requirements: 6.1, 6.2, 6.3, 6.4_

- [ ] 12. Implement Settings-gated haptic and sound feedback
  - [ ] 12.1 Extend `PreferencesStore` with `soundEnabled`/`vibrationEnabled` boolean preferences (default true) plus setters and flows; wire the Settings/Profile toggles
    - _Requirements: 7.7_
  - [ ] 12.2 Add a Hilt-provided `FeedbackController` wrapping `SoundPool` (bet/win/lose) and the system `Vibrator`; play/suppress per current settings within ~150 ms, support overlapping events via independent streams, and no-op silently when the device lacks a vibrator
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6_
  - [ ] 12.3 Invoke `FeedbackController` from `GameViewModel`/`GameScreen` on bet placed, win, lose, and result reveal
    - _Requirements: 7.1, 7.3, 7.4_

### Documentation

- [ ] 13. Reconcile base spec task checklist with the implemented code
  - Audit `.kiro/specs/bau-cua-online-game/tasks.md` against `server/` and `app/`; mark each item completed where its full behavior exists, and not-completed (with an annotation of remaining sub-behaviors) where absent or partial
  - _Requirements: 13.1, 13.2, 13.3, 13.4_

## Task Dependency Graph

```json
{
  "waves": [
    { "wave": 1, "tasks": ["1", "2", "4", "6"] },
    { "wave": 2, "tasks": ["3", "5", "7", "9", "12"] },
    { "wave": 3, "tasks": ["8", "10", "11"] },
    { "wave": 4, "tasks": ["13"] }
  ]
}
```

```mermaid
graph TD
    T1[1. PresenceService single source] --> T5[5. Perf instrumentation]
    T2[2. Atomic bet linkage] --> T3[3. Batched settlement]
    T3 --> T5
    T4[4. Production CORS]
    T6[6. Session-aware Splash] --> T7[7. GameUiState Loading/Error/Ready]
    T7 --> T8[8. Drift-free countdown]
    T7 --> T10[10. Dice animation]
    T7 --> T11[11. Chip + balance animation]
    T6 --> T9[9. Transition animations]
    T12[12. Haptic + sound] --> T11
    T1 --> T13[13. Doc reconciliation]
    T2 --> T13
    T3 --> T13
    T4 --> T13
```

## Notes

- Backend tasks 2 and 3 are test-first against Correctness Properties 1–4; task 1 against Property 5; task 4 against Property 6; client task 8 against Property 7.
- No Prisma schema migration is required; only the write path of `placeBet`/`settleRound` and one new env var (`CORS_ORIGINS`) change on the backend.
- The deposit/PayOS module is intentionally untouched (requirements Assumptions #1).
