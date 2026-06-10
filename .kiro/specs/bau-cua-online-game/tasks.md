# Implementation Plan

## Overview

This plan delivers Bầu Cua Online incrementally. The MVP comes first (auth, wallet, rooms, the realtime round loop, betting, settlement, and history), followed by retention features (chat, daily reward, leaderboard), the admin console, and finally hardening and deployment.

Each task is a coding step grounded in `design.md` and references the requirements it satisfies. Backend logic is built test-first where the design defines correctness properties (ledger consistency, atomic settlement, payout formula, refunds). The work targets two new top-level folders — `server/` (NestJS) and `admin/` (React/Next.js) — plus the existing `app/` Android project.

## Tasks

### Phase 1 — Backend Foundation (Auth + Wallet)

- [x] 1. Scaffold the NestJS backend project
  - Create `server/` with a NestJS app (main.ts, app.module.ts), TypeScript config, ESLint/Prettier, and npm scripts (start:dev, build, test, test:e2e)
  - Add `@nestjs/config` with an env schema (DATABASE_URL, JWT_ACCESS_SECRET, JWT_REFRESH_SECRET, REDIS_HOST, REDIS_PORT, PORT) and fail-fast validation
  - Add global `ValidationPipe` (whitelist, forbidNonWhitelisted, transform) and a global exception filter producing `{ statusCode, error, message, fields? }`
  - Add Swagger setup at `/docs`
  - _Requirements: 18.1, 23.2, 23.3_

- [ ] 2. Set up Prisma and the data model
  - [x] 2.1 Add Prisma, create `schema.prisma` with all enums and models (User, Wallet, WalletTransaction, RefreshToken, GameRoom, GameRound, Bet, GameHistory, ChatMessage, DailyReward) exactly as in design
    - Include WalletTransaction fields: type, amount(signed), balanceBefore, balanceAfter, referenceType, referenceId, createdAt
    - Include Wallet.version for optimistic locking; DailyReward unique(userId, rewardDate)
    - _Requirements: 4.3, 4.4, 15.2, 21.1_
  - [x] 2.2 Create PrismaModule + PrismaService, run the initial migration, and add a seed script that creates one Normal_Room (100/10,000) and one HighRoller_Room (1,000/100,000) and an admin user
    - _Requirements: 5.2, 5.3, 21.2_

- [ ] 3. Implement the Wallet service (atomic ledger core)
  - [x] 3.1 Implement `debit`, `credit`, `refund`, and `adjust` operations that run inside `prisma.$transaction`, enforce non-negative balance, increment Wallet.version, and write a matching WalletTransaction with balanceBefore/After and reference fields
    - _Requirements: 4.3, 4.5, 8.3, 16.6, 18.4, 21.3_
  - [x] 3.2 Implement `getBalance` and paginated `getTransactions` (20/page, newest first)
    - _Requirements: 4.1, 4.2_
  - [x] 3.3 Write unit tests for ledger consistency (sum(transactions)==balance), non-negative rejection, and signed-amount correctness (Properties 1, 2)
    - _Requirements: 4.5, 21.3_

- [x] 4. Implement Auth: registration
  - Implement `/auth/register` with email/username/password validation (password >= 8, valid email), bcrypt hashing, default PLAYER role, 409 on duplicate email/username (field-identified), 400 on invalid fields
  - On account creation, create the Wallet with 10,000 balance and an INITIAL_GRANT transaction (reference REGISTRATION), inside one transaction
  - Exclude passwordHash from all responses
  - Write tests: successful registration grants exactly 10,000 + INITIAL_GRANT; duplicate email/username; invalid password/email
  - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7_

- [x] 5. Implement Auth: login, tokens, refresh, logout
  - [x] 5.1 Implement `/auth/login`: verify credentials, return Access_Token (15m) + Refresh_Token (7d, stored hashed), generic 401 on bad credentials, 403 for banned players
    - _Requirements: 2.1, 2.2, 2.3, 2.4_
  - [x] 5.2 Implement JWT access strategy + `JwtAccessGuard`; protected endpoints return 401 without a valid token
    - _Requirements: 2.5_
  - [x] 5.3 Implement `/auth/refresh` (rotate token, 401 on expired/invalid), `/auth/logout` (revoke refresh token), and `/auth/me`
    - _Requirements: 3.1, 3.2, 3.3_
  - [x] 5.4 Implement a `BannedGuard` and a `RolesGuard` + `@Roles` decorator for later admin use; write e2e tests for login, refresh, logout, and banned-login rejection
    - _Requirements: 2.4, 16.7_

- [x] 6. Implement Users module
  - Implement `/users/profile` (PATCH avatar/username) and `/users/change-password`
  - _Requirements: 1, 20.5_

- [x] 7. Add Redis provider and auth rate limiting
  - Add ioredis provider/module; configure `@nestjs/throttler` for auth endpoints at 5 requests / 60s returning 429
  - _Requirements: 19.1, 23.2_

### Phase 2 — Game Logic (Rooms, Rounds, Bets, Settlement)

- [ ] 8. Implement Rooms module
  - Implement `/rooms` (list active rooms with type, min/max bet, current player count) and `/rooms/:id`
  - Enforce the Normal_Room and HighRoller_Room bet-limit profiles from the seed/definition
  - Reject banned players from joining with 403 (enforced in join path)
  - _Requirements: 5.1, 5.2, 5.3, 6.4_

- [ ] 9. Implement the Game Engine: dice + settlement (pure logic, unit-tested first)
  - [ ] 9.1 Implement `rollDice()` using Node `crypto.randomInt` over the 6 gates with no weak fallback; throw if the secure source is unavailable
    - _Requirements: 9.1, 9.2, 9.5_
  - [ ] 9.2 Implement the pure settlement function: for each bet, matchedCount in dice; if > 0 payout = amount + amount\*matchedCount (WON), else LOST; compute per-user net result
    - _Requirements: 10.1, 10.2, 10.3_
  - [ ] 9.3 Write unit tests for the payout formula (no-match loses, 1/2/3 matches pay multiplier + stake refund) — Property 8
    - _Requirements: 9.2, 9.3, 10.2, 10.3_

- [ ] 10. Implement bet acceptance
  - Implement `placeBet(userId, roomId, gate, amount)` that validates: gate is valid, amount within room min/max, round in BETTING, balance sufficient, player not banned; then debits the wallet (BET_DEBIT, reference BET) and records the Bet — all in one atomic transaction with optimistic-lock retry
  - Write unit/integration tests: insufficient balance rejected (no debit), non-BETTING round rejected, below-min/above-max rejected, invalid gate rejected, banned player rejected, multiple distinct gates allowed
  - _Requirements: 8.1, 8.2, 8.3, 8.4, 8.5, 8.6, 8.7, 8.8, 18.2, 18.4_

- [ ] 11. Implement round settlement and persistence
  - [ ] 11.1 Persist the Dice_Result on the round before publishing; run `settleRound` inside a single DB transaction crediting winners (PAYOUT_CREDIT) and marking losers, never leaving a partial state
    - _Requirements: 9.3, 9.4, 10.1, 10.4, 18.4_
  - [ ] 11.2 Write a GameHistory entry per participating player (room, bets, dice, net result, timestamp) within settlement
    - _Requirements: 11.1_
  - [ ] 11.3 Implement the cancel+refund path: on dice-generation failure or internal error, set round CANCELLED, refund every accepted bet with a BET_REFUND transaction, and mark bets REFUNDED — atomic
    - _Requirements: 7.8, 9.6_
  - [ ] 11.4 Write integration tests for atomic settlement (Property 3) and refund completeness on cancel (Property 7)
    - _Requirements: 9.4, 9.6, 10.4_

- [ ] 12. Implement Game read endpoints
  - Implement `/game/rooms/:roomId/current-round`, `/game/rounds/:roundId/bets/me`, and paginated `/game/history/me` (20/page, newest first)
  - _Requirements: 11.2, 20.7_

### Phase 3 — Realtime Socket.io

- [ ] 13. Implement the Realtime Gateway with authenticated connections
  - Create the Socket.io gateway; authenticate the handshake with the Access_Token, reject missing/invalid tokens and banned players on connect
  - _Requirements: 12.1, 8.8_

- [ ] 14. Implement the per-room RoundOrchestrator (timed lifecycle)
  - [ ] 14.1 Drive each active room through WAITING → BETTING(15s) → LOCKED(2s) → ROLLING(3s) → RESULT(5s) → new round, writing state to PostgreSQL and mirroring currentRound + countdown to Redis
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6_
  - [ ] 14.2 Broadcast `round:state`, `round:countdown`, `round:result`, and `round:cancelled` to room members on every transition (within performance budget)
    - _Requirements: 7.7, 9.4, 22.1_

- [ ] 15. Wire realtime room membership and betting
  - [ ] 15.1 Handle `room:join` (add membership, broadcast player count, send current round + countdown + recent state to the joiner) and `room:leave` (remove, broadcast count)
    - _Requirements: 6.1, 6.2, 6.3_
  - [ ] 15.2 Handle `bet:place` over socket: call the Game Engine bet acceptance, emit `bet:placed` + `wallet:updated` to the player and broadcast `bet:placed` to the room; emit `bet:error` on rejection
    - _Requirements: 8.1, 8.9, 12.2_
  - [ ] 15.3 On settlement, emit `wallet:updated` with net win/loss to each participating player
    - _Requirements: 10.5_
  - [ ] 15.4 Add Redis-backed rate limiting for `bet:place` (10/10s)
    - _Requirements: 19.2_

- [ ] 16. Implement reconnect grace period and presence
  - On disconnect, mark the member DISCONNECTED and hold the room slot in Redis with a 30–60s TTL; on reconnect within the window restore the player to the same room + current round; on TTL expiry remove the member and broadcast the updated count
  - Handle resubscribe-on-reconnect sending current round state and remaining countdown
  - _Requirements: 6.5, 6.6, 6.7, 12.3_

### Phase 4 — Android Client MVP

- [ ] 17. Add mobile dependencies and app skeleton
  - Add to `gradle/libs.versions.toml` and `app/build.gradle.kts`: Retrofit, OkHttp logging, kotlinx.serialization + converter, Hilt + KSP, DataStore, Navigation Compose, lifecycle-viewmodel-compose, socket.io-client, Coil, Lottie
  - Create `BauCuaApp` (@HiltAndroidApp), update MainActivity, and lay out the package structure (core/data/domain/ui/di)
  - _Requirements: 20.2_

- [ ] 18. Implement networking and token handling
  - [ ] 18.1 Implement `PreferencesStore` (DataStore) for tokens + settings, `ApiClient` (Retrofit+OkHttp), `AuthInterceptor` (attach access token)
    - _Requirements: 3.4_
  - [ ] 18.2 Implement `TokenAuthenticator` that refreshes the access token on 401 and retries; on refresh failure clears tokens and routes to Login
    - _Requirements: 20.6_
  - [ ] 18.3 Implement `SocketManager` wrapping socket.io-client, exposing typed Kotlin Flows per server event and authenticating with the access token
    - _Requirements: 12.1, 12.2, 12.3_

- [ ] 19. Implement auth screens and navigation
  - Implement Splash (route to Home if valid token else Login), Login, and Register screens with ViewModels/StateFlow and repositories; show the virtual-coin no-monetary-value notice at registration
  - Set up the Navigation Compose graph
  - _Requirements: 20.1, 20.2, 23.4, 1, 2, 3.4_

- [ ] 20. Implement Home, Room List, and Wallet display
  - Implement Home (avatar, username, balance, navigation actions) and Room List (rooms with limits + player counts); wire wallet balance from `/wallet/me`
  - _Requirements: 4.1, 5.1, 20.2_

- [ ] 21. Implement the Game screen
  - [ ] 21.1 Render the six-gate bet table, selectable chips, countdown, and dice result area; model screen state as Loading / Error(retry) / Ready and never render a partial board
    - _Requirements: 20.3, 20.7_
  - [ ] 21.2 Join the room over socket, collect round/countdown/bet/wallet flows, and place bets via `bet:place`; reflect `wallet:updated` and `bet:error`
    - _Requirements: 8.1, 8.9, 12.2_
  - [ ] 21.3 Show the Result dialog on `round:result` with dice and net win/loss; handle `round:cancelled` by resetting the board
    - _Requirements: 20.4, 7.8_
  - [ ] 21.4 Handle socket reconnect restoring the current round and countdown
    - _Requirements: 12.3, 6.6_

- [ ] 22. Implement History and Settings screens
  - Implement History (paged game history) and Settings (sound, vibration, avatar selection, logout that clears tokens and routes to Login)
  - _Requirements: 11.2, 20.5, 3.4_

### Phase 5 — Retention Features

- [ ] 23. Implement Daily Reward
  - Implement `/wallet/daily-reward`: credit 5,000 once per calendar day (DAILY_REWARD transaction), reject second claim same day, apply optional streak bonus (1,000/day up to 5,000); enforce one claim via the unique constraint
  - Write tests for single-claim-per-day (Property 5) and streak bonus
  - _Requirements: 15.1, 15.2, 15.3_

- [ ] 24. Implement Leaderboard
  - Implement `/leaderboard/coins`, `/leaderboard/wins`, `/leaderboard/today` (top 100 each); broadcast `leaderboard:updated` to subscribed players when rankings change
  - Add a Leaderboard screen on mobile
  - _Requirements: 14.1, 14.2, 14.3, 14.4, 20.2_

- [ ] 25. Implement In-Room Chat
  - Implement `chat:send`: membership check (403 if not a member), 1–200 char length, reject whitespace-only and no-meaningful-content (only punctuation/symbols/repeated emojis/special chars); persist and broadcast `chat:message` with username + timestamp; send 50 most recent on join; Redis rate limit 5/10s
  - Add chat UI to the Game screen
  - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.5, 19.3_

### Phase 6 — Admin Console (later phase)

- [ ] 26. Implement Admin backend endpoints
  - [ ] 26.1 Implement `/admin/users` (paged), `/admin/users/:id/ban`, `/admin/users/:id/unban` with ADMIN RolesGuard; on ban, persist isBanned first then disconnect active sockets, and on disconnect failure keep the ban and force disconnect on next socket event
    - _Requirements: 16.1, 16.2, 16.3, 16.4, 16.7_
  - [ ] 26.2 Implement `/admin/users/:id/adjust-coins` (signed, ADMIN_ADJUSTMENT, reject below-zero), `/admin/rounds` (paged), `/admin/users/:id/transactions` (paged), `/admin/stats` (total players, active today, coins in circulation)
    - _Requirements: 16.5, 16.6, 17.1, 17.2, 17.3, 17.4_

- [ ] 27. Implement the Admin web console
  - Scaffold a React/Next.js + Ant Design app under `admin/`; implement login, user management (list/ban/unban/adjust), room oversight, round/transaction views, and the statistics dashboard against the admin API
  - _Requirements: 16.1, 17.1, 17.2, 17.3, 17.4_

### Phase 7 — Hardening, Performance, and Deployment

- [ ] 28. Add cross-cutting validation and anti-cheat tests
  - Add e2e tests asserting server-only outcomes (Property 4), bet timing (Property 6), schema rejection of malformed payloads, and the rate limits (auth/bet/chat)
  - _Requirements: 18.1, 18.2, 18.3, 19.1, 19.2, 19.3_

- [ ] 29. Verify performance budgets
  - Add load/timing tests: round state broadcast < 500ms, bet accept/reject < 300ms under 100 concurrent players, API p95 < 800ms
  - _Requirements: 22.1, 22.2, 22.3_

- [ ] 30. Containerize and document
  - Create `docker-compose.yml` (api, postgres, redis, nginx) with env-driven secrets and TLS termination for production; verify Swagger is served; document setup in a README
  - _Requirements: 23.1, 23.2, 23.3_

## Task Dependency Graph

```json
{
  "waves": [
    { "wave": 1, "tasks": ["1", "17"] },
    { "wave": 2, "tasks": ["2", "7", "18"] },
    { "wave": 3, "tasks": ["3", "8", "19"] },
    { "wave": 4, "tasks": ["4", "9", "23"] },
    { "wave": 5, "tasks": ["5", "10", "20"] },
    { "wave": 6, "tasks": ["6", "11", "13"] },
    { "wave": 7, "tasks": ["12", "14", "24", "25", "26"] },
    { "wave": 8, "tasks": ["15", "27"] },
    { "wave": 9, "tasks": ["16", "21", "28", "29", "30"] },
    { "wave": 10, "tasks": ["22"] }
  ]
}
```

```mermaid
graph TD
    T1[1. NestJS scaffold] --> T2[2. Prisma + data model]
    T2 --> T3[3. Wallet service]
    T3 --> T4[4. Auth: registration]
    T4 --> T5[5. Auth: login/tokens]
    T5 --> T6[6. Users module]
    T1 --> T7[7. Redis + auth rate limit]

    T2 --> T8[8. Rooms module]
    T3 --> T9[9. Game Engine: dice + settlement]
    T3 --> T10[10. Bet acceptance]
    T9 --> T10
    T8 --> T10
    T9 --> T11[11. Settlement + persistence]
    T10 --> T11
    T11 --> T12[12. Game read endpoints]

    T5 --> T13[13. Realtime Gateway auth]
    T7 --> T13
    T13 --> T14[14. RoundOrchestrator]
    T11 --> T14
    T14 --> T15[15. Realtime membership + betting]
    T10 --> T15
    T15 --> T16[16. Reconnect grace + presence]

    T17[17. Mobile deps + skeleton] --> T18[18. Networking + tokens]
    T5 --> T18
    T18 --> T19[19. Auth screens + nav]
    T18 --> T20[20. Home/Rooms/Wallet]
    T8 --> T20
    T18 --> T21[21. Game screen]
    T15 --> T21
    T16 --> T21
    T18 --> T22[22. History + Settings]
    T12 --> T22

    T3 --> T23[23. Daily reward]
    T11 --> T24[24. Leaderboard]
    T13 --> T24
    T13 --> T25[25. In-room chat]
    T7 --> T25

    T5 --> T26[26. Admin backend]
    T13 --> T26
    T26 --> T27[27. Admin web console]

    T15 --> T28[28. Anti-cheat/validation tests]
    T14 --> T29[29. Performance budgets]
    T1 --> T30[30. Docker + docs]
    T7 --> T30
```

## Notes

- Build order favors the MVP: complete Phases 1–4 for a playable online game, then layer Phases 5–7.
- Backend correctness tasks (3, 9, 10, 11) are test-first because they map directly to the design's Correctness Properties (ledger consistency, payout formula, atomic settlement, refund completeness).
- Bet placement is realtime-only via the `bet:place` socket event; the REST game endpoints are read/account operations.
- The mobile track (Phase 4) depends only on Phase 1–3 backend contracts and can begin once auth, rooms, and the realtime loop are available; tasks 17–22 may proceed in parallel with Phase 5 backend work.
- The Admin console (Phase 6) and deployment hardening (Phase 7) are intentionally last and do not block the MVP.
