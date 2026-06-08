# Design Document

## Overview

Bầu Cua Online is a realtime, server-authoritative dice game built around three deployable units: a NestJS backend that owns all game logic, a Kotlin/Jetpack Compose Android client, and a later-phase React/Next.js admin console. This document specifies the architecture, data model, game engine, realtime protocol, REST API, security model, mobile architecture, and testing/deployment strategy required to satisfy the 23 requirements in `requirements.md`.

The central design principle is **server authority**: the backend is the only component that generates dice results, validates bets, and mutates wallet balances. The client never sends an outcome, a balance, or a payout — it only sends intent (which gate, how much) and renders the state the server broadcasts. This eliminates the entire class of client-side cheating.

The workspace is structured as follows:

```
BauCua/
├── app/          # existing Android Compose scaffold (com.example.bau_cua)
├── server/       # NEW NestJS backend (to be created)
├── admin/        # NEW React/Next.js admin console (later phase)
└── .kiro/specs/  # this spec
```

## Architecture

### High-Level Architecture

```mermaid
flowchart TB
    subgraph Mobile["Android Client (Jetpack Compose)"]
        UI[Compose Screens]
        VM[ViewModels / StateFlow]
        REPO[Repositories]
        NET[Retrofit + OkHttp]
        SOCK[Socket.io Client]
    end

    subgraph Backend["NestJS Backend (Authoritative)"]
        REST[REST Controllers]
        GW[Realtime Gateway - Socket.io]
        ENGINE[Game Engine / Round Orchestrator]
        SVC[Domain Services]
    end

    subgraph Data["Data Layer"]
        PG[(PostgreSQL via Prisma)]
        RD[(Redis)]
    end

    Admin[Admin Console - Next.js] -->|REST + JWT| REST

    VM --> REPO --> NET -->|REST/JSON + JWT| REST
    VM --> REPO --> SOCK -->|WebSocket + JWT| GW

    REST --> SVC
    GW --> ENGINE
    ENGINE --> SVC
    SVC --> PG
    ENGINE --> RD
    GW --> RD
```

- **PostgreSQL** is the single source of truth for accounts, wallets, transactions, rounds, bets, history, and chat.
- **Redis** holds ephemeral realtime state: per-room current round + countdown, online presence, reconnect grace slots, and rate-limit counters. Redis is never the source of truth for money.
- **REST** handles account and data operations; **Socket.io** handles the realtime game loop.

### Authoritative Server Model (Anti-Cheat)

| Concern             | Where it lives                           | Why                                                           |
| ------------------- | ---------------------------------------- | ------------------------------------------------------------- |
| Dice randomization  | Backend Game Engine (`crypto.randomInt`) | Client cannot predict or supply outcome                       |
| Bet validation      | Backend Game Engine                      | Limits, balance, round state, ban status enforced server-side |
| Wallet mutation     | Backend Wallet Service (DB transaction)  | Money only changes inside atomic transactions                 |
| Round lifecycle     | Backend Round Orchestrator               | Timing is server-driven, client only renders countdown        |
| Outcome/payout calc | Backend Game Engine                      | Client-supplied outcomes/balances are ignored entirely        |

## Components and Interfaces

### Backend Module Structure (NestJS)

```
server/src/
├── main.ts                 # bootstrap, Swagger, global pipes/filters
├── app.module.ts
├── config/                 # @nestjs/config, env validation
├── prisma/                 # PrismaModule + PrismaService
├── common/                 # guards, decorators, filters, interceptors, dto base
├── auth/                   # register, login, refresh, logout, JWT strategies, guards
├── users/                  # profile, change password
├── wallet/                 # balance, transactions, internal debit/credit API
├── rooms/                  # room list, join/leave, membership, bet limits
├── game/                   # GameEngine, RoundOrchestrator, settlement, bets
├── realtime/               # Socket.io Gateway, socket auth, presence, reconnect
├── chat/                   # message validation + persistence + broadcast
├── leaderboard/            # ranking queries + broadcast
├── reward/                 # daily reward + login streak
├── admin/                  # user mgmt, coin adjustment, oversight, stats
└── redis/                  # ioredis provider + helpers
```

| Module             | Responsibilities                                                                                             | Requirements            |
| ------------------ | ------------------------------------------------------------------------------------------------------------ | ----------------------- |
| `auth`             | Registration, login, token issuance/refresh, logout, bcrypt, JWT strategies, role + socket guards            | 1, 2, 3, 23             |
| `users`            | Profile read/update, change password                                                                         | 1                       |
| `wallet`           | Balance read, paginated transactions, atomic debit/credit/refund/adjust with balanceBefore/After + reference | 4, 21                   |
| `rooms`            | Room definitions, membership, bet-limit profiles, join/leave/reconnect                                       | 5, 6                    |
| `game`             | Round lifecycle orchestration, dice randomization, bet acceptance, settlement, history                       | 7, 8, 9, 10, 11, 18     |
| `realtime`         | Socket auth handshake, event routing, presence, reconnect grace, broadcasts                                  | 6, 8, 9, 10, 12, 14, 16 |
| `chat`             | Message validation (length + meaningful content), persistence, broadcast, history                            | 13, 19                  |
| `leaderboard`      | Top-coins, top-wins, today rankings, broadcast                                                               | 14                      |
| `reward`           | Daily reward (1/day), streak bonus                                                                           | 15                      |
| `admin`            | User list, ban/unban, coin adjustment, round/transaction oversight, stats, ADMIN guard                       | 16, 17                  |
| `common`           | Global exception filter, validation pipe, throttler config, response shape                                   | 18, 19, 23              |
| `prisma` / `redis` | Persistence + ephemeral state providers                                                                      | 21                      |

## Data Models

### Prisma Schema

```prisma
// schema.prisma

enum UserRole {
  PLAYER
  ADMIN
}

enum TransactionType {
  INITIAL_GRANT
  BET_DEBIT
  PAYOUT_CREDIT
  BET_REFUND
  DAILY_REWARD
  ADMIN_ADJUSTMENT
}

enum ReferenceType {
  REGISTRATION
  BET
  ROUND
  DAILY_REWARD
  ADMIN
}

enum RoomType {
  NORMAL
  HIGH_ROLLER
}

enum RoomStatus {
  ACTIVE
  MAINTENANCE
  DISABLED
}

enum RoundState {
  WAITING
  BETTING
  LOCKED
  ROLLING
  RESULT
  CANCELLED
}

enum GateType {
  BAU
  CUA
  TOM
  CA
  GA
  NAI
}

enum BetStatus {
  PENDING
  WON
  LOST
  REFUNDED
}

model User {
  id           String   @id @default(uuid())
  email        String   @unique
  username     String   @unique
  passwordHash String
  avatarUrl    String?
  role         UserRole @default(PLAYER)
  isBanned     Boolean  @default(false)
  bannedAt     DateTime?
  createdAt    DateTime @default(now())
  updatedAt    DateTime @updatedAt

  wallet        Wallet?
  bets          Bet[]
  transactions  WalletTransaction[]
  refreshTokens RefreshToken[]
  histories     GameHistory[]
  chatMessages  ChatMessage[]
  dailyRewards  DailyReward[]

  @@index([role])
  @@index([isBanned])
}

model Wallet {
  id        String   @id @default(uuid())
  userId    String   @unique
  balance   Int      @default(10000)
  version   Int      @default(0)   // optimistic locking
  createdAt DateTime @default(now())
  updatedAt DateTime @updatedAt

  user User @relation(fields: [userId], references: [id], onDelete: Cascade)
}

model WalletTransaction {
  id            String          @id @default(uuid())
  userId        String
  type          TransactionType
  amount        Int             // signed: debits negative, credits positive
  balanceBefore Int
  balanceAfter  Int
  referenceType ReferenceType
  referenceId   String?         // bet id / round id / daily reward id
  description   String?
  createdAt     DateTime        @default(now())

  user User @relation(fields: [userId], references: [id], onDelete: Cascade)

  @@index([userId, createdAt])
  @@index([referenceType, referenceId])
}

model RefreshToken {
  id        String   @id @default(uuid())
  userId    String
  tokenHash String   @unique
  expiresAt DateTime
  revokedAt DateTime?
  createdAt DateTime @default(now())

  user User @relation(fields: [userId], references: [id], onDelete: Cascade)

  @@index([userId])
}

model GameRoom {
  id        String     @id @default(uuid())
  name      String
  type      RoomType
  minBet    Int
  maxBet    Int
  status    RoomStatus @default(ACTIVE)
  createdAt DateTime   @default(now())
  updatedAt DateTime   @updatedAt

  rounds GameRound[]

  @@index([status])
}

model GameRound {
  id        String     @id @default(uuid())
  roomId    String
  state     RoundState @default(WAITING)
  dice1     GateType?
  dice2     GateType?
  dice3     GateType?
  startedAt DateTime   @default(now())
  lockedAt  DateTime?
  rolledAt  DateTime?
  endedAt   DateTime?
  cancelledReason String?

  room      GameRoom      @relation(fields: [roomId], references: [id])
  bets      Bet[]
  histories GameHistory[]

  @@index([roomId, state])
  @@index([roomId, startedAt])
}

model Bet {
  id        String    @id @default(uuid())
  userId    String
  roundId   String
  gate      GateType
  amount    Int
  status    BetStatus @default(PENDING)
  payout    Int       @default(0)   // total credited on win (stake refund + winnings)
  profit    Int       @default(0)   // net for this bet
  createdAt DateTime  @default(now())
  settledAt DateTime?

  user  User      @relation(fields: [userId], references: [id])
  round GameRound @relation(fields: [roundId], references: [id])

  @@index([roundId])
  @@index([userId, createdAt])
}

model GameHistory {
  id          String   @id @default(uuid())
  userId      String
  roundId     String
  roomId      String
  diceResult  GateType[]   // [dice1, dice2, dice3]
  totalBet    Int
  totalPayout Int
  netResult   Int          // totalPayout - totalBet
  createdAt   DateTime @default(now())

  user  User      @relation(fields: [userId], references: [id])
  round GameRound @relation(fields: [roundId], references: [id])

  @@index([userId, createdAt])
  @@index([userId, netResult])
}

model ChatMessage {
  id        String   @id @default(uuid())
  roomId    String
  userId    String
  username  String
  content   String
  createdAt DateTime @default(now())

  user User @relation(fields: [userId], references: [id])

  @@index([roomId, createdAt])
}

model DailyReward {
  id         String   @id @default(uuid())
  userId     String
  rewardDate DateTime @db.Date   // calendar day claimed
  amount     Int
  streakDay  Int      @default(1)
  createdAt  DateTime @default(now())

  user User @relation(fields: [userId], references: [id])

  @@unique([userId, rewardDate])
  @@index([userId])
}
```

Key integrity rules:

- `Wallet.version` supports optimistic locking; every balance mutation increments it.
- `WalletTransaction` always records `balanceBefore`, `balanceAfter`, `amount` (signed), `referenceType`, `referenceId` — satisfying Requirement 4.3 and enabling Requirement 21.3 (sum of amounts == current balance).
- `DailyReward.@@unique([userId, rewardDate])` enforces one claim per calendar day (Requirement 15.2).

## Game Engine Design

### Round Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> WAITING
    WAITING --> BETTING: start round
    BETTING --> LOCKED: 15s elapsed
    LOCKED --> ROLLING: 2s elapsed
    ROLLING --> RESULT: 3s elapsed, dice generated + persisted
    RESULT --> BETTING: 5s elapsed, new round created
    BETTING --> CANCELLED: internal error
    LOCKED --> CANCELLED: internal error
    ROLLING --> CANCELLED: dice generation failed
    CANCELLED --> BETTING: refunds done, new round after short delay
```

### Orchestration Model

Each active room is driven by a single in-process `RoundOrchestrator` (one timer per room). The orchestrator:

1. Owns the authoritative state transitions and timing.
2. Writes round state changes to PostgreSQL (source of truth).
3. Mirrors `currentRound` + `countdown` to Redis (`room:{roomId}:currentRound`, `room:{roomId}:countdown`) so reconnecting/joining clients get instant state.
4. Emits state transitions via the Realtime Gateway.

> Single-instance assumption for MVP. For horizontal scaling later, orchestrators are pinned to one node per room (e.g., via a Redis lock / sticky assignment); this is called out as a future concern, not MVP.

### Dice Randomization (Requirement 9)

```
GATES = [BAU, CUA, TOM, CA, GA, NAI]

function rollDice():
    # crypto.randomInt is cryptographically secure (Node crypto)
    return [
        GATES[crypto.randomInt(0, 6)],
        GATES[crypto.randomInt(0, 6)],
        GATES[crypto.randomInt(0, 6)],
    ]
```

- Uses Node's `crypto.randomInt` only. **No fallback** to `Math.random` or any weaker source (Requirement 9.5).
- If `rollDice()` throws or the source is unavailable, the orchestrator runs the **cancel + refund** path (Requirement 9.6 / 7.8): transition round to `CANCELLED`, refund every accepted bet with a `BET_REFUND` transaction, broadcast `round:cancelled`, then start a new round after a short delay.

### Win/Loss Settlement Algorithm (Requirements 9, 10)

```
function settleRound(round):
    dice = [round.dice1, round.dice2, round.dice3]
    BEGIN DB TRANSACTION
        for bet in round.bets where status == PENDING:
            matched = count(dice == bet.gate)
            if matched > 0:
                winnings = bet.amount * matched
                payout   = bet.amount + winnings   # stake refund + winnings
                creditWallet(bet.userId, payout,
                             type=PAYOUT_CREDIT,
                             referenceType=BET, referenceId=bet.id)
                bet.status = WON
                bet.payout = payout
                bet.profit = winnings
            else:
                # stake already debited at placement time; nothing returned
                bet.status = LOST
                bet.payout = 0
                bet.profit = -bet.amount
            bet.settledAt = now()
        upsertGameHistoryPerUser(round)   # aggregate per participating user
    COMMIT
    emitWalletUpdatedAndNetResultPerUser(round)
```

The stake is debited at placement (Requirement 8.3), so settlement only ever **credits** winners (stake refund + winnings). Losers keep their already-debited stake. All mutations happen inside one DB transaction (Requirement 9.4 / 10.4 / 18.4).

## Betting Flow and Concurrency

### Bet Placement Sequence

```mermaid
sequenceDiagram
    participant C as Client
    participant GW as Realtime Gateway
    participant GE as Game Engine
    participant W as Wallet Service
    participant DB as PostgreSQL

    C->>GW: bet:place {roomId, gate, amount}
    GW->>GE: validated payload + userId (from JWT)
    GE->>GE: check round in BETTING
    GE->>GE: check gate valid, amount in [min,max], not banned
    GE->>W: debit(userId, amount) [DB transaction]
    W->>DB: SELECT wallet (optimistic version)
    alt balance >= amount
        W->>DB: UPDATE wallet SET balance-=amount, version+=1 WHERE version=v
        W->>DB: INSERT WalletTransaction(BET_DEBIT, balanceBefore/After, ref=bet)
        W->>DB: INSERT Bet(PENDING)
        W-->>GE: ok, newBalance
        GE-->>GW: accepted
        GW-->>C: bet:placed + wallet:updated
        GW-->>C: broadcast bet:placed to room (no amount leakage beyond policy)
    else insufficient / version conflict
        W-->>GE: reject
        GE-->>GW: bet:error
        GW-->>C: bet:error {reason}
    end
```

### Concurrency Strategy

- Wallet mutations use **optimistic locking** via `Wallet.version`. On a conflicting update (version mismatch), the operation retries within the transaction a bounded number of times, then fails cleanly.
- Each bet acceptance and each round settlement is a single atomic `prisma.$transaction` (Requirement 18.4).
- Because the stake is only ever debited once and credited once, and every mutation writes a `WalletTransaction`, the invariant `sum(transactions.amount) == wallet.balance` holds (Requirement 21.3). A periodic reconciliation check can assert this in tests/monitoring.

## Realtime Design (Socket.io)

### Connection Authentication

The client supplies the Access_Token in the Socket.io handshake (`auth: { token }`). A `WsAuthGuard` / gateway `handleConnection` verifies the JWT, loads the user, rejects banned users and missing/invalid tokens (Requirements 12.1, 8.8, 16).

### Events

**Client → Server**

| Event        | Payload                    | Notes                      |
| ------------ | -------------------------- | -------------------------- |
| `room:join`  | `{ roomId }`               | join membership, subscribe |
| `room:leave` | `{ roomId }`               | leave membership           |
| `bet:place`  | `{ roomId, gate, amount }` | validated + rate-limited   |
| `chat:send`  | `{ roomId, content }`      | validated + rate-limited   |

**Server → Client**

| Event                                 | Payload                                      | Requirement |
| ------------------------------------- | -------------------------------------------- | ----------- |
| `room:joined`                         | `{ room, currentRound, countdown, players }` | 6.1, 6.2    |
| `room:user_joined` / `room:user_left` | `{ playerCount }`                            | 6.1, 6.3    |
| `round:state`                         | `{ roundId, state, countdown }`              | 7.7         |
| `round:countdown`                     | `{ roundId, remainingMs }`                   | 7.7         |
| `round:result`                        | `{ roundId, dice:[g,g,g] }`                  | 9.4         |
| `round:cancelled`                     | `{ roundId, reason }`                        | 7.8, 9.6    |
| `bet:placed`                          | `{ betId, gate, ... }`                       | 8.9         |
| `bet:error`                           | `{ reason }`                                 | 8.4–8.7     |
| `wallet:updated`                      | `{ balance, netResult? }`                    | 8.9, 10.5   |
| `leaderboard:updated`                 | `{ board }`                                  | 14.4        |
| `chat:message`                        | `{ username, content, ts }`                  | 13.1        |

### Reconnect Grace Period (Requirement 6.5–6.7)

```mermaid
sequenceDiagram
    participant C as Client
    participant GW as Gateway
    participant RD as Redis

    Note over C,GW: connection drops
    GW->>RD: set member status DISCONNECTED, hold slot TTL 30-60s
    GW-->>GW: broadcast presence (still counted, marked away)
    alt reconnect within grace
        C->>GW: reconnect (JWT) + room:join
        GW->>RD: clear DISCONNECTED, restore slot
        GW-->>C: room:joined {currentRound, countdown}
    else grace expires
        RD-->>GW: TTL expiry
        GW->>GW: remove from membership
        GW-->>GW: broadcast updated player count
    end
```

### Ban Disconnect Handling (Requirement 16.2–16.3)

When an admin bans a player, the backend marks `isBanned=true` (persisted first), then attempts to disconnect any active socket. If the disconnect call fails, the ban still stands: every subsequent REST and socket action is rejected by the auth guards, and the next socket event triggers a forced disconnect. The ban is never rolled back due to a disconnect failure.

## REST API Design

| Module      | Method | Path                                | Auth    | Description                   |
| ----------- | ------ | ----------------------------------- | ------- | ----------------------------- |
| auth        | POST   | `/auth/register`                    | public  | Create account + 10,000 grant |
| auth        | POST   | `/auth/login`                       | public  | Issue access + refresh tokens |
| auth        | POST   | `/auth/refresh`                     | refresh | New access token              |
| auth        | POST   | `/auth/logout`                      | access  | Revoke refresh token          |
| auth        | GET    | `/auth/me`                          | access  | Current user profile          |
| users       | PATCH  | `/users/profile`                    | access  | Update avatar/username        |
| users       | PATCH  | `/users/change-password`            | access  | Change password               |
| wallet      | GET    | `/wallet/me`                        | access  | Current balance               |
| wallet      | GET    | `/wallet/transactions`              | access  | Paged transactions (20)       |
| reward      | POST   | `/wallet/daily-reward`              | access  | Claim daily reward            |
| rooms       | GET    | `/rooms`                            | access  | List active rooms             |
| rooms       | GET    | `/rooms/:id`                        | access  | Room detail                   |
| game        | GET    | `/game/rooms/:roomId/current-round` | access  | Current round snapshot        |
| game        | GET    | `/game/rounds/:roundId/bets/me`     | access  | My bets for a round           |
| game        | GET    | `/game/history/me`                  | access  | Paged game history (20)       |
| leaderboard | GET    | `/leaderboard/coins`                | access  | Top 100 by balance            |
| leaderboard | GET    | `/leaderboard/wins`                 | access  | Top 100 by net winnings       |
| leaderboard | GET    | `/leaderboard/today`                | access  | Top 100 today                 |
| admin       | GET    | `/admin/users`                      | ADMIN   | Paged user list               |
| admin       | PATCH  | `/admin/users/:id/ban`              | ADMIN   | Ban player                    |
| admin       | PATCH  | `/admin/users/:id/unban`            | ADMIN   | Unban player                  |
| admin       | POST   | `/admin/users/:id/adjust-coins`     | ADMIN   | +/- coin adjustment           |
| admin       | GET    | `/admin/rounds`                     | ADMIN   | Paged rounds                  |
| admin       | GET    | `/admin/users/:id/transactions`     | ADMIN   | Paged transactions            |
| admin       | GET    | `/admin/stats`                      | ADMIN   | Platform statistics           |

Bet placement is realtime-only (`bet:place` socket event) to keep the authoritative timing loop coherent; the REST endpoints are read/account operations.

Representative shapes:

```
POST /auth/register
req:  { email, username, password }
res:  { id, email, username, role, wallet: { balance } }

POST /auth/login
req:  { email, password }
res:  { accessToken, refreshToken, user }

POST /auth/refresh
req:  { refreshToken }
res:  { accessToken }

POST /wallet/daily-reward
res:  { amount, streakDay, balance }  | 409 already-claimed

POST /admin/users/:id/adjust-coins
req:  { amount: signedInt, reason }
res:  { balance }  | 400 if would go below zero
```

## Authentication & Authorization

- **Passwords**: bcrypt hash (cost 10–12), never returned (Requirement 1.2).
- **Access token**: JWT, 15-minute expiry, carries `sub`, `role` (Requirement 2.2).
- **Refresh token**: opaque/JWT stored hashed in `RefreshToken`, 7-day expiry, rotated on refresh, revoked on logout (Requirement 3.1–3.3).
- **Guards**: `JwtAccessGuard` (REST), `WsAuthGuard` (socket handshake), `RolesGuard` + `@Roles(ADMIN)` for admin endpoints (Requirement 16.7).
- **Banned enforcement**: a `BannedGuard` (or inline check) rejects banned users on login (403), REST, and socket events (Requirements 2.4, 6.4, 8.8, 16).
- **Generic auth errors**: login failures return 401 without revealing which field was wrong (Requirement 2.3).

## Rate Limiting & Anti-Cheat

- `@nestjs/throttler` for REST: auth endpoints 5 requests / 60s (Requirement 19.1).
- Redis-backed counters for socket events: `bet:place` 10 / 10s (Requirement 19.2), `chat:send` 5 / 10s (Requirement 19.3). Counters keyed by `userId:event`.
- Global `ValidationPipe` (whitelist + forbidNonWhitelisted + transform) rejects malformed payloads (Requirement 18.1).
- Server-authoritative summary: dice, payouts, balances derived only from server state; any client-supplied outcome/balance/payout is ignored (Requirement 18.3).

## Mobile Client Architecture

### Package Structure (`com.example.bau_cua`)

```
com.example.bau_cua/
├── BauCuaApp.kt              # @HiltAndroidApp
├── MainActivity.kt
├── core/
│   ├── network/
│   │   ├── ApiClient.kt           # Retrofit + OkHttp
│   │   ├── AuthInterceptor.kt     # attach access token
│   │   ├── TokenAuthenticator.kt  # refresh on 401 (Req 20.6)
│   │   └── SocketManager.kt       # Socket.io wrapper, event flows
│   ├── datastore/
│   │   └── PreferencesStore.kt    # tokens + settings (DataStore)
│   └── util/
├── data/
│   ├── remote/                # AuthApi, WalletApi, RoomApi, GameApi, LeaderboardApi
│   ├── model/                 # DTOs (kotlinx.serialization)
│   └── repository/            # AuthRepository, GameRepository, WalletRepository, ...
├── domain/
│   └── usecase/               # LoginUseCase, PlaceBetUseCase, GetWalletUseCase, ...
├── ui/
│   ├── navigation/AppNavGraph.kt
│   ├── screen/
│   │   ├── splash/  auth/  home/  rooms/  game/  history/  leaderboard/  settings/
│   ├── component/             # BauCuaCell, DiceItem, CoinChip, ResultDialog, Countdown
│   └── theme/                 # Color, Theme, Type
└── di/                        # NetworkModule, RepositoryModule, AppModule (Hilt)
```

### Patterns

- **MVVM + StateFlow**: each screen has a `ViewModel` exposing an immutable UI state `StateFlow`. The Game screen consumes a merged flow of REST snapshot + socket events.
- **SocketManager** exposes typed Kotlin `Flow`s per server event; the `GameViewModel` collects them and reduces into game UI state.
- **TokenAuthenticator** transparently refreshes the access token on a 401 and retries the original request (Requirement 20.6); on refresh failure it clears tokens and routes to Login.
- **Navigation** via Navigation Compose; Splash decides Home vs Login based on stored token (Requirement 20.1).

### Screen → Requirement Mapping

| Screen           | Requirement                            |
| ---------------- | -------------------------------------- |
| Splash           | 20.1                                   |
| Login / Register | 1, 2, 20.2, 23.4 (virtual-coin notice) |
| Home             | 4 (balance), 20.2                      |
| Room List        | 5, 20.2                                |
| Game             | 7, 8, 9, 10, 12, 20.3, 20.4, 20.7      |
| History          | 10, 11, 20.2                           |
| Leaderboard      | 14, 20.2                               |
| Settings         | 20.5                                   |

### Game Screen State

The Game screen state is one of `Loading`, `Error(retry)`, or `Ready(...)`. If any required data (bet table, room state, current round, wallet balance) fails to load, the screen shows the `Error` state with a retry action and never renders a partial board (Requirement 20.7).

### Theme Colors

| Token      | Hex       |
| ---------- | --------- |
| Primary    | `#B71C1C` |
| Secondary  | `#FFD54F` |
| Background | `#3E2723` |
| Card       | `#5D4037` |
| Success    | `#4CAF50` |
| Error      | `#E53935` |
| Text       | `#FFF8E1` |

### New Gradle Dependencies (add to `gradle/libs.versions.toml`)

- Retrofit + OkHttp (`com.squareup.retrofit2`, `com.squareup.okhttp3:logging-interceptor`)
- kotlinx.serialization + `retrofit2-kotlinx-serialization-converter`
- Hilt (`com.google.dagger:hilt-android`, `hilt-compiler`, `androidx.hilt:hilt-navigation-compose`)
- DataStore (`androidx.datastore:datastore-preferences`)
- Navigation Compose (`androidx.navigation:navigation-compose`)
- Socket.io client (`io.socket:socket.io-client`)
- ViewModel Compose (`androidx.lifecycle:lifecycle-viewmodel-compose`)
- Coil (`io.coil-kt:coil-compose`) for avatars, Lottie (`com.airbnb.android:lottie-compose`) for animations
- KSP plugin for Hilt

## Correctness Properties

These invariants must hold at all times and are the basis for the property/integration tests in the testing strategy.

### Property 1: Ledger consistency

For every Player, `sum(WalletTransaction.amount)` equals `Wallet.balance`. Every balance mutation writes exactly one transaction with matching `balanceBefore`/`balanceAfter`.

**Validates: Requirements 21.3**

### Property 2: Non-negative balance

`Wallet.balance >= 0` after every committed operation; a bet or admin adjustment that would breach this is rejected before any write.

**Validates: Requirements 4.5, 8.4, 16.6**

### Property 3: Atomic settlement

A Round is never observed partially settled: all bet debits/credits for a Round commit together or not at all.

**Validates: Requirements 9.4, 10.4, 18.4**

### Property 4: Server-only outcomes

`Dice_Result`, payouts, and balances are derived solely from server state; no client-supplied outcome/balance/payout ever affects them.

**Validates: Requirements 9.2, 18.3**

### Property 5: Single daily claim

At most one `DailyReward` row exists per `(userId, calendar day)`, enforced by the unique constraint.

**Validates: Requirements 15.2**

### Property 6: Bet timing

A Bet is accepted only while its Round is in `BETTING`; any other state rejects it without mutating the wallet.

**Validates: Requirements 7.3, 8.7**

### Property 7: Refund completeness

When a Round is `CANCELLED`, every accepted Bet receives exactly one `BET_REFUND` equal to its stake.

**Validates: Requirements 7.8, 9.6**

### Property 8: Payout formula

For a winning Bet whose gate appears `N` times, the credit equals `amount + amount*N` (stake refund + winnings); a losing Bet credits nothing.

**Validates: Requirements 9.2, 9.3, 10.2, 10.3**

## Error Handling

- **Global exception filter** maps domain errors to a consistent shape: `{ statusCode, error, message, fields? }`.
- **Validation errors** (400) list each invalid field (Requirements 1.5, 18.1).
- **Domain errors**: 401 auth, 403 banned/role, 409 conflict/already-claimed, 422/400 bet-rule violations.
- **Socket errors** are emitted as `bet:error` / `chat:error` events rather than throwing across the wire.
- **Round cancellation** is surfaced as `round:cancelled` with a reason; clients reset the board and wait for the next round.

## Testing Strategy

### Backend

| Test                                                   | Type                 | Requirement   |
| ------------------------------------------------------ | -------------------- | ------------- |
| Registration grants exactly 10,000 + INITIAL_GRANT txn | unit/e2e             | 1.6           |
| No-match bet loses stake                               | unit                 | 9.3, 10.3     |
| 1/2/3 matches pay stake + amount×N                     | unit                 | 9.2, 10.2     |
| Insufficient balance rejected, no debit                | unit                 | 8.4           |
| Bet on non-BETTING round rejected                      | unit                 | 8.7           |
| Bet below min / above max rejected                     | unit                 | 8.5           |
| Invalid gate rejected                                  | unit                 | 8.6           |
| Banned player cannot bet/join/login                    | e2e                  | 2.4, 6.4, 8.8 |
| Dice-gen failure → CANCELLED + BET_REFUND              | unit                 | 9.6, 7.8      |
| Settlement atomicity (no partial balance)              | integration          | 9.4, 10.4     |
| sum(transactions) == balance invariant                 | property/integration | 21.3          |
| Daily reward once per day                              | e2e                  | 15.1, 15.2    |
| Admin adjust cannot go below zero                      | unit                 | 16.6          |
| Rate limits (auth/bet/chat)                            | e2e                  | 19            |
| Chat meaningful-content validation                     | unit                 | 13.5          |

### Mobile

- Login flow, token persistence, Splash routing.
- Join room → receive `room:joined` with countdown.
- Place bet → optimistic UI + `wallet:updated`.
- Countdown rendering synced to `round:countdown`.
- Result dialog on `round:result`.
- Reconnect after connection drop restores room/round (Requirement 6.5–6.7, 12.3).
- Game screen error-state-with-retry when data fails (20.7).

## Deployment

`docker-compose.yml` services:

| Service    | Image / Build    | Notes                                       |
| ---------- | ---------------- | ------------------------------------------- |
| `api`      | build `./server` | NestJS, exposes Swagger at `/docs`          |
| `postgres` | `postgres:16`    | volume-backed                               |
| `redis`    | `redis:7`        | realtime state + rate limits                |
| `nginx`    | `nginx`          | TLS termination, reverse proxy (production) |

Environment variables:

```
DATABASE_URL=postgresql://user:password@postgres:5432/baucua
JWT_ACCESS_SECRET=...
JWT_REFRESH_SECRET=...
REDIS_HOST=redis
REDIS_PORT=6379
PORT=3000
```

- TLS for all API + Socket.io traffic in production (Requirement 23.1).
- Secrets only from env (Requirement 23.2).
- Swagger exposed for all REST endpoints (Requirement 23.3).

## Design Decisions and Rationale

1. **PostgreSQL + Prisma over MongoDB** — wallet correctness needs ACID transactions and row-level consistency. Bet debit, settlement credit, and transaction logging must be atomic; Postgres transactions plus the `WalletTransaction` ledger make balances auditable and reconcilable (`sum == balance`).

2. **Server-authoritative randomization** — the only robust anti-cheat is to never let the client influence the outcome. Dice are generated with `crypto.randomInt` server-side and persisted before broadcast.

3. **Redis for realtime, Postgres as source of truth** — countdowns, presence, and reconnect slots are high-frequency, ephemeral, and tolerant of loss; Redis serves them with low latency. Money and history live only in Postgres.

4. **Single `CANCELLED` round state** — rather than separate `ERROR`/`ABORTED` states, one `CANCELLED` state (with a `cancelledReason`) covers crypto-random failure and other internal errors. Simpler state machine, one refund path.

5. **Debit-on-placement + refund-on-win** — debiting the stake immediately prevents a player from betting coins they no longer have, and makes the betting UI honest. Winners receive stake refund + winnings as a single `PAYOUT_CREDIT`; losers simply keep the already-debited stake. Cancelled rounds refund via `BET_REFUND`.

6. **Reconnect grace period (30–60s)** — mobile networks drop frequently. Holding the room slot in Redis for a short window lets a player rejoin the same round seamlessly instead of being kicked on every blip, while still cleaning up genuinely-gone players.

7. **Bet placement over socket only** — the round timing loop is authoritative and realtime; routing bets through the same channel keeps validation against the live round state coherent and avoids REST/socket race windows.

## Requirements Traceability

| Requirement              | Design Component(s)                                                |
| ------------------------ | ------------------------------------------------------------------ |
| 1 Registration           | `auth`, `users`, `wallet` (INITIAL_GRANT), User/Wallet models      |
| 2 Login & tokens         | `auth`, JWT strategies, BannedGuard                                |
| 3 Refresh & logout       | `auth`, RefreshToken model, rotation/revoke                        |
| 4 Wallet & transactions  | `wallet`, WalletTransaction model (balanceBefore/After, reference) |
| 5 Room listing & limits  | `rooms`, GameRoom model, RoomType profiles                         |
| 6 Join/leave/reconnect   | `rooms`, `realtime`, Redis grace slot, presence                    |
| 7 Round lifecycle        | `game` RoundOrchestrator, RoundState, CANCELLED path               |
| 8 Placing bets           | `game`, `wallet`, bet sequence, validations                        |
| 9 Dice randomization     | `game` Game Engine, `crypto.randomInt`, cancel+refund              |
| 10 Win/loss settlement   | `game` settlement algorithm, DB transaction                        |
| 11 Game history          | `game`, GameHistory model                                          |
| 12 Realtime comm         | `realtime` gateway, socket auth, event set                         |
| 13 In-room chat          | `chat`, ChatMessage model, content validation                      |
| 14 Leaderboard           | `leaderboard`, broadcast                                           |
| 15 Daily reward          | `reward`, DailyReward model, unique constraint                     |
| 16 Admin user mgmt       | `admin`, RolesGuard, ban + disconnect-fail handling                |
| 17 Admin oversight       | `admin`, paged queries, stats                                      |
| 18 Anti-cheat/validation | `common` ValidationPipe, server-authoritative engine               |
| 19 Rate limiting         | `@nestjs/throttler`, Redis counters                                |
| 20 Mobile screens/nav    | Mobile architecture, navigation, error-state, refresh              |
| 21 Persistence/integrity | Prisma models, transaction ledger invariant                        |
| 22 Performance           | Orchestrator timing, Redis caching, broadcast budgets              |
| 23 Security/config       | env secrets, TLS, Swagger, virtual-coin notice                     |
