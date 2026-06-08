# Requirements Document

## Introduction

Bầu Cua Online is a realtime multiplayer entertainment application based on the traditional Vietnamese dice game "Bầu Cua Tôm Cá". The application uses **virtual coins only** with no real-money deposit, withdrawal, or purchase, in order to remain an entertainment product and avoid gambling-related legal exposure.

The system consists of a NestJS backend that acts as the **authoritative game master** (all randomization, validation, and balance changes happen server-side to prevent client cheating), a Kotlin/Jetpack Compose Android client, and a later-phase React/Next.js admin console. Realtime gameplay is delivered through Socket.io while account and data operations use a REST/JSON API secured with JWT.

Players register an account, receive an initial grant of virtual coins, join betting rooms, place bets on six gates (Bầu, Cua, Tôm, Cá, Gà, Nai) during a timed betting window, and receive payouts based on three server-rolled dice. The system tracks wallet balances, transaction history, game history, leaderboards, in-room chat, and daily rewards.

This document specifies functional and non-functional requirements for the full product. The MVP scope (registration, login, wallet, room list, join room, realtime countdown, place bet, server-side randomization, win/loss calculation, wallet update, game history, logout) is delivered first; chat, daily reward, leaderboard, and the admin console are subsequent phases but are specified here for completeness.

## Glossary

- **System**: The complete Bầu Cua Online application (backend, mobile client, admin console) acting as one unit, unless a more specific component is named.
- **Backend**: The NestJS server that owns all authoritative game logic, randomization, persistence, and validation.
- **Game_Engine**: The Backend subsystem that manages round lifecycle, dice randomization, and win/loss settlement.
- **Auth_Service**: The Backend subsystem responsible for registration, login, token issuance, and token refresh.
- **Wallet_Service**: The Backend subsystem responsible for virtual coin balances and recording wallet transactions.
- **Room_Service**: The Backend subsystem responsible for room definitions, membership, and bet-limit enforcement.
- **Chat_Service**: The Backend subsystem responsible for in-room chat messages.
- **Reward_Service**: The Backend subsystem responsible for daily rewards and login streaks.
- **Leaderboard_Service**: The Backend subsystem responsible for computing and serving ranking data.
- **Realtime_Gateway**: The Backend Socket.io gateway that broadcasts and receives realtime events.
- **Admin_Console**: The React/Next.js administrative web application.
- **Mobile_Client**: The Kotlin/Jetpack Compose Android application.
- **Player**: An authenticated end user who participates in games.
- **Admin**: A user with the ADMIN role who manages users, rooms, and data.
- **Virtual_Coin**: The non-monetary in-game currency; it has no cash value and cannot be deposited, withdrawn, or purchased.
- **Wallet**: A Player's virtual coin balance record.
- **Wallet_Transaction**: A recorded change to a Wallet balance (grant, bet debit, payout credit, bet refund, daily reward, admin adjustment) with a type, a signed amount, the balance before the change, the resulting balance after the change, a reference to the originating entity, and a timestamp.
- **Room**: A game space with a defined bet-limit profile. Two types exist: Normal_Room (minimum bet 100, maximum bet 10,000 per gate) and HighRoller_Room (minimum bet 1,000, maximum bet 100,000 per gate).
- **Gate**: One of the six bettable symbols: Bau, Cua, Tom, Ca, Ga, Nai.
- **Round**: A single play cycle in a Room that transitions through the states WAITING, BETTING, LOCKED, ROLLING, and RESULT, or to CANCELLED when an internal error prevents normal completion.
- **Round_State**: One of WAITING, BETTING, LOCKED, ROLLING, RESULT, or CANCELLED.
- **Bet**: A Player's wager of a specified Virtual_Coin amount on a specific Gate during the BETTING state of a Round.
- **Dice_Result**: The set of three Gate symbols produced by the Game_Engine for a Round.
- **Payout**: The Virtual_Coin amount credited to a Player when a bet Gate appears in the Dice_Result.
- **Game_History**: A Player-scoped record of completed Rounds the Player participated in, including bets, Dice_Result, and net win/loss.
- **Leaderboard**: A ranked list of Players by a metric (total coins, total wins, or today's net winnings).
- **Daily_Reward**: A one-per-calendar-day grant of Virtual_Coins claimable by a Player.
- **Access_Token**: A short-lived JWT proving Player identity for API and Socket.io requests.
- **Refresh_Token**: A long-lived token used to obtain a new Access_Token.
- **Banned_Player**: A Player whose account has been disabled by an Admin and who cannot authenticate or play.

## Requirements

### Requirement 1: Player Registration

**User Story:** As a new user, I want to register an account with email, username, and password, so that I can access the game and receive starting coins.

#### Acceptance Criteria

1. WHEN a registration request is submitted with a unique email, a unique username, and a password of at least 8 characters, THE Auth_Service SHALL create a new Player account and return a success response.
2. THE Auth_Service SHALL store the password as a bcrypt hash and SHALL exclude the password hash from all responses.
3. IF a registration request uses an email that already exists, THEN THE Auth_Service SHALL reject the request with a 409 Conflict error identifying the email field.
4. IF a registration request uses a username that already exists, THEN THE Auth_Service SHALL reject the request with a 409 Conflict error identifying the username field.
5. IF a registration request is missing a required field or contains a password shorter than 8 characters or a malformed email, THEN THE Auth_Service SHALL reject the request with a 400 Bad Request error describing each invalid field.
6. WHEN a Player account is created, THE Wallet_Service SHALL create a Wallet for that Player with an initial balance of 10,000 Virtual_Coins and SHALL record a Wallet_Transaction of type INITIAL_GRANT for the 10,000 coins.
7. WHEN a Player account is created, THE Auth_Service SHALL assign the Player the PLAYER role by default.

### Requirement 2: Player Login and Token Issuance

**User Story:** As a registered user, I want to log in with my credentials, so that I receive tokens that authorize my access to the game.

#### Acceptance Criteria

1. WHEN a login request is submitted with an email and a password that matches a stored Player account, THE Auth_Service SHALL return an Access_Token and a Refresh_Token.
2. THE Auth_Service SHALL set the Access_Token expiry to 15 minutes and the Refresh_Token expiry to 7 days.
3. IF a login request provides credentials that do not match any Player account, THEN THE Auth_Service SHALL reject the request with a 401 Unauthorized error and SHALL NOT reveal whether the email or the password was incorrect.
4. IF a login request is submitted for a Banned_Player, THEN THE Auth_Service SHALL reject the request with a 403 Forbidden error indicating the account is banned.
5. WHEN a request to a protected endpoint is received without a valid Access_Token, THE Backend SHALL reject the request with a 401 Unauthorized error.

### Requirement 3: Token Refresh and Logout

**User Story:** As a logged-in user, I want my session to refresh automatically and to be able to log out, so that I stay authenticated securely and can end my session.

#### Acceptance Criteria

1. WHEN a refresh request is submitted with a valid, unexpired Refresh_Token, THE Auth_Service SHALL issue a new Access_Token.
2. IF a refresh request is submitted with an expired or invalid Refresh_Token, THEN THE Auth_Service SHALL reject the request with a 401 Unauthorized error.
3. WHEN a Player submits a logout request, THE Auth_Service SHALL invalidate the Player's Refresh_Token.
4. WHEN a Player logs out, THE Mobile_Client SHALL delete the stored Access_Token and Refresh_Token from DataStore and SHALL navigate to the Login screen.

### Requirement 4: Wallet Balance and Transaction History

**User Story:** As a Player, I want to view my coin balance and transaction history, so that I can track how my coins change over time.

#### Acceptance Criteria

1. WHEN an authenticated Player requests the Wallet balance, THE Wallet_Service SHALL return the Player's current Virtual_Coin balance.
2. WHEN an authenticated Player requests transaction history, THE Wallet_Service SHALL return the Player's Wallet_Transactions ordered from newest to oldest in pages of 20 records.
3. THE Wallet_Service SHALL record each Wallet_Transaction with a type, a signed amount, the balance before the change, the resulting balance after the change, a reference type and reference identifier linking it to the originating Bet, Round, or Daily_Reward where applicable, and a creation timestamp.
4. THE Wallet_Service SHALL support the Wallet_Transaction types INITIAL_GRANT, BET_DEBIT, PAYOUT_CREDIT, BET_REFUND, DAILY_REWARD, and ADMIN_ADJUSTMENT.
5. THE Wallet_Service SHALL maintain Wallet balances as non-negative integers at all times.

### Requirement 5: Room Listing and Bet Limits

**User Story:** As a Player, I want to browse available rooms with their bet limits, so that I can choose a room that matches my coin balance.

#### Acceptance Criteria

1. WHEN an authenticated Player requests the room list, THE Room_Service SHALL return all active Rooms with each Room's type, minimum bet, maximum bet, and current Player count.
2. THE Room_Service SHALL define every Normal_Room with a minimum bet of 100 Virtual_Coins and a maximum bet of 10,000 Virtual_Coins per Gate.
3. THE Room_Service SHALL define every HighRoller_Room with a minimum bet of 1,000 Virtual_Coins and a maximum bet of 100,000 Virtual_Coins per Gate.

### Requirement 6: Joining, Leaving, and Reconnecting to a Room

**User Story:** As a Player, I want to join, leave, and reconnect to a game room, so that I can participate in rounds, stop when I choose, and recover from brief connection drops.

#### Acceptance Criteria

1. WHEN an authenticated Player requests to join a Room, THE Room_Service SHALL add the Player to the Room membership and THE Realtime_Gateway SHALL broadcast an updated Player count to all members of that Room.
2. WHEN a Player joins a Room, THE Realtime_Gateway SHALL send the current Round state and remaining countdown time to that Player.
3. WHEN a Player leaves a Room, THE Room_Service SHALL remove the Player from the Room membership and THE Realtime_Gateway SHALL broadcast an updated Player count to the remaining members.
4. IF a Banned_Player attempts to join a Room, THEN THE Room_Service SHALL reject the request with a 403 Forbidden error.
5. IF a Player's Socket.io connection drops, THEN THE Realtime_Gateway SHALL mark the Player as DISCONNECTED in the Room and SHALL keep the Player's Room slot for a reconnect grace period of 30 to 60 seconds.
6. IF the Player reconnects within the grace period, THEN THE Realtime_Gateway SHALL restore the Player to the same Room and the current Round state.
7. IF the Player does not reconnect within the grace period, THEN THE Room_Service SHALL remove the Player from the Room and THE Realtime_Gateway SHALL broadcast an updated Player count to the remaining members.

### Requirement 7: Round Lifecycle Management

**User Story:** As a Player, I want each round to follow a predictable timed sequence, so that I know when to bet and when results appear.

#### Acceptance Criteria

1. THE Game_Engine SHALL progress each Round through the states WAITING, BETTING, LOCKED, ROLLING, and RESULT in that order.
2. WHILE a Round is in the BETTING state, THE Game_Engine SHALL accept bets for a duration of 15 seconds.
3. WHEN the BETTING duration elapses, THE Game_Engine SHALL transition the Round to the LOCKED state for 2 seconds and SHALL reject all further bets for that Round.
4. WHEN the LOCKED duration elapses, THE Game_Engine SHALL transition the Round to the ROLLING state for 3 seconds.
5. WHEN the ROLLING duration elapses, THE Game_Engine SHALL transition the Round to the RESULT state for 5 seconds and SHALL publish the Dice_Result.
6. WHEN the RESULT duration elapses, THE Game_Engine SHALL create a new Round in the BETTING state for the same Room.
7. WHILE a Round transitions between states, THE Realtime_Gateway SHALL broadcast the new state and the remaining countdown time to all members of the Room.
8. IF the Game_Engine cannot complete a Round due to an internal error such as a failed Dice_Result generation, THEN THE Game_Engine SHALL transition the Round to the CANCELLED state, refund all accepted Bets for that Round, notify all members of the Room, and create a new Round in the BETTING state after a short delay.

### Requirement 8: Placing Bets

**User Story:** As a Player, I want to place bets on one or more gates during the betting window, so that I can win coins based on the dice result.

#### Acceptance Criteria

1. WHILE a Round is in the BETTING state, WHEN a Player places a Bet specifying a valid Gate and an amount within the Room's bet limits, THE Game_Engine SHALL accept the Bet, debit the amount from the Player's Wallet, record a Wallet_Transaction of type BET_DEBIT, and record the Bet against the Round.
2. THE Game_Engine SHALL allow a Player to place Bets on multiple distinct Gates within the same Round.
3. THE Game_Engine SHALL debit the Player's Wallet immediately when a Bet is accepted.
4. IF a Player places a Bet when the Player's Wallet balance is less than the Bet amount, THEN THE Game_Engine SHALL reject the Bet with an insufficient-balance error and SHALL NOT change the Wallet balance.
5. IF a Player places a Bet with an amount below the Room's minimum bet or above the Room's maximum bet, THEN THE Game_Engine SHALL reject the Bet with a bet-limit error and SHALL NOT change the Wallet balance.
6. IF a Player places a Bet on a Gate that is not one of Bau, Cua, Tom, Ca, Ga, or Nai, THEN THE Game_Engine SHALL reject the Bet with a validation error.
7. IF a Player places a Bet referencing a Round that is not in the BETTING state, THEN THE Game_Engine SHALL reject the Bet with a betting-closed error and SHALL NOT change the Wallet balance.
8. IF a Banned_Player attempts to place a Bet, THEN THE Game_Engine SHALL reject the Bet with a 403 Forbidden error.
9. WHEN a Bet is accepted, THE Realtime_Gateway SHALL broadcast the bet event to the Room and SHALL send the Player's updated Wallet balance to that Player.

### Requirement 9: Server-Authoritative Dice Randomization

**User Story:** As a Player, I want the dice results to be generated only by the server, so that no client can cheat or predict the outcome.

#### Acceptance Criteria

1. WHEN a Round enters the ROLLING state, THE Game_Engine SHALL generate a Dice_Result consisting of three independently selected Gate symbols using a server-side cryptographically secure random source.
2. THE Game_Engine SHALL generate the Dice_Result without accepting, reading, or trusting any value supplied by a client.
3. THE Game_Engine SHALL persist the Dice_Result associated with the Round before publishing it.
4. WHEN the Dice_Result is determined, THE Realtime_Gateway SHALL broadcast the three Gate symbols to all members of the Room.
5. IF the server-side cryptographic random source fails or is unavailable, THEN THE Game_Engine SHALL NOT fall back to a weaker random source.
6. IF Dice_Result generation fails, THEN THE Game_Engine SHALL transition the Round to the CANCELLED state, refund all accepted Bets for that Round, record a Wallet_Transaction of type BET_REFUND for each refund, notify all members of the Room through the Realtime_Gateway, and create a new Round in the BETTING state after a short delay.

### Requirement 10: Win and Loss Settlement

**User Story:** As a Player, I want my winnings and losses calculated correctly when the dice are revealed, so that my balance reflects the outcome fairly.

#### Acceptance Criteria

1. WHEN a Round enters the RESULT state, THE Game_Engine SHALL settle every Bet in the Round against the Dice_Result.
2. WHERE a Bet's Gate appears N times in the Dice_Result with N greater than zero, THE Game_Engine SHALL credit the Player a Payout equal to the Bet amount multiplied by N plus a refund of the original Bet amount, and SHALL record a Wallet_Transaction of type PAYOUT_CREDIT.
3. WHERE a Bet's Gate does not appear in the Dice_Result, THE Game_Engine SHALL retain the already-debited Bet amount and SHALL credit no Payout for that Bet.
4. THE Game_Engine SHALL perform all Bet debits and Payout credits for a Round within database transactions so that a Wallet balance never reflects a partially settled Round.
5. WHEN settlement completes for a Player, THE Realtime_Gateway SHALL send the Player's updated Wallet balance and net win/loss for the Round to that Player.

### Requirement 11: Game History

**User Story:** As a Player, I want to review my past rounds and outcomes, so that I can see my betting record over time.

#### Acceptance Criteria

1. WHEN a Round is settled, THE Game_Engine SHALL record a Game_History entry for each participating Player including the Room, the Player's Bets, the Dice_Result, the net win/loss, and the settlement timestamp.
2. WHEN an authenticated Player requests Game_History, THE Backend SHALL return the Player's Game_History entries ordered from newest to oldest in pages of 20 records.

### Requirement 12: Realtime Communication

**User Story:** As a Player, I want game events delivered in realtime, so that countdowns, bets, and results update instantly without manual refresh.

#### Acceptance Criteria

1. WHEN a Socket.io connection is established, THE Realtime_Gateway SHALL authenticate the connection using a valid Access_Token and SHALL reject connections without one.
2. WHEN a Player subscribes to a Room, THE Realtime_Gateway SHALL deliver round state changes, countdown updates, bet-placed events, Dice_Result events, and wallet-updated events for that Room to the Player.
3. IF a Socket.io connection is lost, WHEN the Mobile_Client reconnects with a valid Access_Token, THEN THE Realtime_Gateway SHALL resubscribe the Player to the Room and SHALL send the current Round state and remaining countdown time.

### Requirement 13: In-Room Chat

**User Story:** As a Player, I want to send and read chat messages within a room, so that I can interact with other players during the game.

#### Acceptance Criteria

1. WHEN an authenticated Player who is a member of a Room sends a chat message of 1 to 200 characters that contains meaningful text content, THE Chat_Service SHALL persist the message and THE Realtime_Gateway SHALL broadcast the message with the sender's username and timestamp to all members of the Room.
2. IF a Player sends a chat message exceeding 200 characters, THEN THE Chat_Service SHALL reject the message with a validation error.
3. IF a Player who is not a member of a Room attempts to send a chat message to that Room, THEN THE Chat_Service SHALL reject the message with a 403 Forbidden error.
4. WHEN a Player joins a Room, THE Chat_Service SHALL send the 50 most recent chat messages of that Room to the Player.
5. IF a chat message contains only whitespace, or contains no meaningful text content and consists only of punctuation, symbols, repeated emojis, or special characters, THEN THE Chat_Service SHALL reject the message with a validation error.

### Requirement 14: Leaderboard

**User Story:** As a Player, I want to see leaderboards, so that I can compare my standing with other players.

#### Acceptance Criteria

1. WHEN an authenticated Player requests the top-coins Leaderboard, THE Leaderboard_Service SHALL return the top 100 Players ranked by current Wallet balance in descending order.
2. WHEN an authenticated Player requests the top-wins Leaderboard, THE Leaderboard_Service SHALL return the top 100 Players ranked by cumulative net winnings in descending order.
3. WHEN an authenticated Player requests the today Leaderboard, THE Leaderboard_Service SHALL return the top 100 Players ranked by net winnings within the current calendar day in descending order.
4. WHEN a Leaderboard is updated, THE Realtime_Gateway SHALL broadcast the updated Leaderboard to subscribed Players.

### Requirement 15: Daily Reward

**User Story:** As a Player, I want to claim a daily coin reward, so that I can keep playing and be rewarded for returning.

#### Acceptance Criteria

1. WHEN an authenticated Player claims the Daily_Reward and has not claimed it during the current calendar day, THE Reward_Service SHALL credit 5,000 Virtual_Coins to the Player's Wallet and SHALL record a Wallet_Transaction of type DAILY_REWARD.
2. IF a Player attempts to claim the Daily_Reward more than once within the same calendar day, THEN THE Reward_Service SHALL reject the request with an already-claimed error and SHALL NOT change the Wallet balance.
3. WHERE login-streak bonuses are enabled, WHEN a Player claims the Daily_Reward on consecutive calendar days, THE Reward_Service SHALL add a streak bonus of 1,000 Virtual_Coins per consecutive day up to a maximum bonus of 5,000 Virtual_Coins.

### Requirement 16: Admin User Management

**User Story:** As an Admin, I want to manage player accounts and balances, so that I can moderate the platform and resolve issues.

#### Acceptance Criteria

1. WHEN an Admin requests the user list, THE Admin_Console SHALL display Players with their username, email, role, Wallet balance, and ban status.
2. WHEN an Admin bans a Player, THE Backend SHALL mark the Player as a Banned_Player, SHALL prevent that Player from authenticating, joining Rooms, and placing Bets, and THE Realtime_Gateway SHALL disconnect any active Socket.io connection for that Player.
3. IF the ban is persisted successfully but the active Socket.io disconnection fails, THEN THE Backend SHALL keep the Player banned, SHALL reject all future REST and Socket.io actions from that Player, and SHALL force the disconnection on the next socket event.
4. WHEN an Admin unbans a Banned_Player, THE Backend SHALL restore the Player's ability to authenticate, join Rooms, and place Bets.
5. WHEN an Admin adjusts a Player's Wallet balance by a positive or negative amount, THE Wallet_Service SHALL apply the adjustment and SHALL record a Wallet_Transaction of type ADMIN_ADJUSTMENT.
6. IF a Wallet adjustment would reduce a Player's balance below zero, THEN THE Wallet_Service SHALL reject the adjustment with a validation error and SHALL NOT change the Wallet balance.
7. IF a request to any administrative endpoint is made by a user without the ADMIN role, THEN THE Backend SHALL reject the request with a 403 Forbidden error.

### Requirement 17: Admin Game and Data Oversight

**User Story:** As an Admin, I want to view game data and statistics, so that I can monitor activity and detect anomalies.

#### Acceptance Criteria

1. WHEN an Admin requests Room management data, THE Admin_Console SHALL display all Rooms with their type, bet limits, and current Player counts.
2. WHEN an Admin requests Round data, THE Backend SHALL return Rounds with their Dice_Results, associated Bets, and outcomes in pages of 20 records.
3. WHEN an Admin requests Wallet_Transaction data for a Player, THE Backend SHALL return that Player's Wallet_Transactions in pages of 20 records.
4. WHEN an Admin requests platform statistics, THE Backend SHALL return the total number of Players, the number of active Players within the current calendar day, and the total Virtual_Coins in circulation.

### Requirement 18: Anti-Cheat and Input Validation

**User Story:** As a platform owner, I want all game-affecting input validated server-side, so that clients cannot cheat or corrupt game state.

#### Acceptance Criteria

1. THE Backend SHALL validate every API and Socket.io payload against a defined schema and SHALL reject any payload with missing or malformed fields with a validation error.
2. WHEN a Bet is received, THE Game_Engine SHALL verify, before accepting it, that the Gate is valid, the amount is within the Room's bet limits, the referenced Round is in the BETTING state, the Player's balance is sufficient, and the Player is not a Banned_Player.
3. THE Game_Engine SHALL derive the Dice_Result, all Payouts, and all balance changes exclusively from server-side state and SHALL ignore any client-supplied outcome, balance, or payout values.
4. THE Backend SHALL execute each Bet acceptance and each Round settlement as an atomic database transaction so that concurrent operations cannot produce an inconsistent Wallet balance.

### Requirement 19: Rate Limiting and Abuse Prevention

**User Story:** As a platform owner, I want request rates limited, so that spam and abuse cannot degrade the service.

#### Acceptance Criteria

1. WHEN a Player exceeds 5 authentication requests within 60 seconds from the same source, THE Backend SHALL reject further authentication requests during that window with a 429 Too Many Requests error.
2. WHEN a Player exceeds 10 Bet placement events within 10 seconds, THE Backend SHALL reject further Bet events during that window with a 429 Too Many Requests error.
3. WHEN a Player exceeds 5 chat messages within 10 seconds, THE Chat_Service SHALL reject further chat messages during that window with a rate-limit error.

### Requirement 20: Mobile Client Screens and Navigation

**User Story:** As a Player, I want a complete set of mobile screens, so that I can perform every player action from my device.

#### Acceptance Criteria

1. WHEN the Mobile_Client launches, THE Mobile_Client SHALL display a Splash screen and SHALL navigate to the Home screen if a valid Access_Token is stored or to the Login screen otherwise.
2. THE Mobile_Client SHALL provide Login, Register, Home, Room List, Game, History, Leaderboard, and Settings screens.
3. WHILE on the Game screen, THE Mobile_Client SHALL display the six Gate bet table, selectable chip amounts, the current Round countdown, and the Dice_Result area.
4. WHEN a Round enters the RESULT state, THE Mobile_Client SHALL display a Result dialog showing the Dice_Result and the Player's net win/loss for the Round.
5. THE Mobile_Client SHALL provide Settings controls for sound, vibration, avatar selection, and logout.
6. WHILE the Access_Token is expired and a valid Refresh_Token is stored, WHEN the Mobile_Client receives a 401 Unauthorized response, THE Mobile_Client SHALL obtain a new Access_Token using the Refresh_Token and SHALL retry the original request.
7. IF any required Game screen data fails to load, including the bet table, Room state, current Round, or Wallet balance, THEN THE Mobile_Client SHALL display an error state with a retry action instead of displaying a partially functional Game screen.

### Requirement 21: Persistence and Data Integrity

**User Story:** As a platform owner, I want game and account data durably stored, so that balances and history survive restarts and remain consistent.

#### Acceptance Criteria

1. THE Backend SHALL persist Players, Wallets, Wallet_Transactions, Rooms, Rounds, Bets, Dice_Results, Game_History, and chat messages in PostgreSQL via Prisma.
2. WHEN the Backend restarts, THE Backend SHALL restore all persisted Wallet balances and historical records without loss.
3. THE Wallet_Service SHALL ensure that the sum of a Player's Wallet_Transaction amounts equals the Player's current Wallet balance at all times.

## Non-Functional Requirements

### Requirement 22: Performance

**User Story:** As a Player, I want fast responses and synchronized countdowns, so that gameplay feels realtime and fair.

#### Acceptance Criteria

1. WHEN a Round state changes, THE Realtime_Gateway SHALL broadcast the change to all Room members within 500 milliseconds.
2. WHEN a Player places a Bet, THE Game_Engine SHALL accept or reject the Bet and respond within 300 milliseconds under a load of 100 concurrent Players in a Room.
3. WHEN an authenticated API request is received, THE Backend SHALL respond within 800 milliseconds for the 95th percentile of requests under normal load.

### Requirement 23: Security and Configuration

**User Story:** As a platform owner, I want secure defaults and documented APIs, so that the system is safe to operate and integrate with.

#### Acceptance Criteria

1. THE Backend SHALL serve all API and Socket.io traffic over TLS in production environments.
2. THE Backend SHALL read JWT secrets, database credentials, and Redis credentials from environment variables and SHALL NOT store secrets in source code.
3. THE Backend SHALL expose Swagger API documentation for all REST endpoints.
4. THE System SHALL display, on the Mobile_Client and at registration, a notice that Virtual_Coins have no monetary value and cannot be purchased, deposited, or withdrawn.
