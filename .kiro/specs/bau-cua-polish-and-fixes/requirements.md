# Requirements Document

## Introduction

This spec is a polish-and-fixes enhancement for the **existing** Bầu Cua Online product (not a greenfield build). The base product is specified in `.kiro/specs/bau-cua-online-game/` and is already implemented: a NestJS 11 + Prisma 7 + PostgreSQL + Redis + Socket.io backend that acts as the authoritative game master (`server/`), and a Kotlin/Jetpack Compose + Hilt Android client (`app/`).

The goal of this enhancement is to make the player experience feel smooth and responsive, and to fix a set of defects discovered in the existing backend. It covers four areas:

- **A. Client UI/UX smoothness** — screen and round-state transition animations, a smooth dice-roll and result-reveal, drift-free realtime countdown, chip-placement and animated balance updates, session-aware Splash navigation, explicit Loading/Error/Ready states with retry on the Game screen, and haptic/sound feedback driven by Settings.
- **B. Backend defect fixes** — inconsistent Room player counting between the room list and the realtime gateway, a race condition when linking a `WalletTransaction` to its originating `Bet` in `placeBet`, sequential per-player wallet loading during round settlement, and over-permissive CORS / Socket.io origin configuration.
- **C. Realtime performance** — keep round-state broadcasts and bet accept/reject within their latency budgets and keep the countdown synchronized across clients.
- **D. Documentation accuracy** — bring the base spec's `tasks.md` in line with what the code actually implements.

This enhancement does **not** introduce new gameplay features or change game rules. It reuses the glossary and system names from the base spec. Where this document references behavior already specified in the base spec, it refines or constrains that behavior rather than redefining it.

> **Important open question (not decided here):** The base requirements state the product uses **virtual coins only** with no real-money deposit, withdrawal, or purchase, yet the codebase contains a `deposit/` module integrating the PayOS real-money payment provider. This is a scope contradiction. This spec records it as an open question / assumption (see "Assumptions and Open Questions") and deliberately does **not** expand, remove, or modify deposit behavior. Resolution is deferred to the product owner.

## Glossary

Terms below extend the base spec glossary (`.kiro/specs/bau-cua-online-game/requirements.md`). Base terms (Backend, Game_Engine, Wallet_Service, Room_Service, Realtime_Gateway, Mobile_Client, Player, Room, Round, Round_State, Gate, Bet, Dice_Result, Wallet, Wallet_Transaction, Access_Token, Refresh_Token, Virtual_Coin, Banned_Player) keep their existing definitions.

- **Splash_Screen**: The Mobile_Client screen shown at launch that decides the initial navigation destination.
- **Game_Screen**: The Mobile_Client screen on which a Player views a Room's Round, places Bets, and sees results.
- **Settings**: The Mobile_Client screen and stored preferences controlling sound, vibration, avatar, and logout.
- **Screen_Load_State**: One of LOADING, READY, or ERROR, describing the data-readiness of the Game_Screen.
- **Countdown_Timer**: The Mobile_Client component that displays the remaining time of the current Round_State.
- **Dice_Animation**: The Mobile_Client animation shown while a Round is in the ROLLING state and during Dice_Result reveal.
- **Chip_Animation**: The Mobile_Client animation shown on a Gate when a Player places a Bet.
- **Balance_Animation**: The Mobile_Client animation that interpolates the displayed Wallet balance from its previous value to its new value.
- **Player_Count**: The number of Players currently present in a Room.
- **Presence_Source**: The single authoritative store (Redis presence records) from which Player_Count is derived.
- **Origin_Allowlist**: The configured set of permitted cross-origin sources for HTTP CORS and Socket.io connections, read from environment variables.
- **Production_Environment**: A Backend deployment whose configured environment indicates production.
- **Project_Documentation**: The base spec's `tasks.md` checklist describing implementation status.

## Requirements

### Requirement 1: Session-Aware Splash Navigation

**User Story:** As a returning Player, I want the app to take me straight to Home when I already have a valid session, so that I do not have to log in again every time.

#### Acceptance Criteria

1. WHEN the Mobile_Client launches and a stored Access_Token is present with an expiry timestamp later than the current device time, THE Splash_Screen SHALL navigate to the Home screen.
2. WHEN the Mobile_Client launches and no Access_Token is stored, THE Splash_Screen SHALL navigate to the Login screen.
3. IF a stored Access_Token has an expiry timestamp at or before the current device time and a stored Refresh_Token is present with an expiry timestamp later than the current device time, THEN THE Mobile_Client SHALL request a new Access_Token, completing the request within 3 seconds.
4. WHEN the Mobile_Client successfully obtains a new Access_Token, THE Splash_Screen SHALL navigate to the Home screen.
5. IF token validation fails, the Refresh_Token is absent or expired, or the token refresh request returns an error or does not complete within 3 seconds, THEN THE Splash_Screen SHALL navigate to the Login screen, displaying an indication that re-authentication is required, and SHALL retain no partial session state.
6. THE Splash_Screen SHALL complete the navigation decision and leave the Splash_Screen within 3 seconds of launch.
7. IF the navigation decision does not complete within 3 seconds of launch, THEN THE Splash_Screen SHALL navigate to the Login screen.

### Requirement 2: Game Screen Load, Error, and Retry States

**User Story:** As a Player, I want clear loading and error feedback on the Game screen, so that I am never stuck on a partially working screen and can retry.

#### Acceptance Criteria

1. WHILE the Game_Screen is fetching required data, including the bet table, Room state, current Round, and Wallet balance, THE Game_Screen SHALL present the LOADING Screen_Load_State and SHALL NOT render any bet table, Round countdown, or Wallet balance values.
2. WHEN all required Game_Screen data has loaded successfully within 10 seconds of the fetch starting, THE Game_Screen SHALL present the READY Screen_Load_State showing the bet table, the current Round countdown, and the Wallet balance.
3. IF any required Game_Screen data returns an error response, fails due to a network or connection failure, or does not complete within 10 seconds of the fetch starting, THEN THE Game_Screen SHALL present the ERROR Screen_Load_State with a retry control and an error indication, and SHALL NOT render any bet table, Round countdown, or Wallet balance values.
4. WHEN the Player activates the retry control in the ERROR Screen_Load_State, THE Game_Screen SHALL re-request the previously failed data and SHALL transition to the LOADING Screen_Load_State.
5. IF the re-requested Game_Screen data again returns an error response, fails due to a network or connection failure, or does not complete within 10 seconds of the re-request starting, THEN THE Game_Screen SHALL return to the ERROR Screen_Load_State with the retry control and an error indication available.

### Requirement 3: Drift-Free Realtime Countdown

**User Story:** As a Player, I want the betting countdown to tick down smoothly and stay in sync with the server, so that I can trust the time I have left to bet.

#### Acceptance Criteria

1. WHILE a Round is in a timed Round_State (BETTING, LOCKED, ROLLING, or RESULT), THE Countdown_Timer SHALL update the displayed remaining time at a rate of at least once per second.
2. WHILE counting down between authoritative server updates, THE Mobile_Client SHALL derive the displayed remaining time from a monotonic local clock so that each successive displayed value is less than or equal to the previous displayed value and never increases.
3. WHEN the Realtime_Gateway delivers an authoritative countdown value, THE Mobile_Client SHALL reconcile the displayed remaining time so that, after reconciliation, the displayed value is within 1 second of the authoritative server value.
4. WHEN a Round transitions to a new Round_State, THE Countdown_Timer SHALL reset the displayed remaining time to the new state's duration as provided by the Realtime_Gateway.
5. IF the locally derived remaining time reaches or falls below zero before the next authoritative server update arrives, THEN THE Countdown_Timer SHALL clamp the displayed remaining time to zero and SHALL NOT display a negative value.
6. IF an authoritative countdown value indicates the displayed remaining time is ahead of the server by more than 1 second, THEN THE Mobile_Client SHALL correct the displayed remaining time downward to match the authoritative server value within 1 second.

### Requirement 4: Screen and Round-State Transition Animations

**User Story:** As a Player, I want transitions between screens and round phases to be animated, so that the app feels smooth rather than abrupt.

#### Acceptance Criteria

1. WHEN the Mobile_Client navigates between screens, THE Mobile_Client SHALL apply a transition animation with a duration between 150 and 400 milliseconds.
2. WHEN a Round changes Round_State, THE Game_Screen SHALL animate the change of the displayed round-state indicator over a duration between 150 and 400 milliseconds.
3. WHILE an animation is in progress, THE Mobile_Client SHALL continue to accept and process Player touch input without discarding, queuing, or delaying it.
4. IF the Player triggers a new navigation while a screen transition animation is in progress, THEN THE Mobile_Client SHALL interrupt the in-progress animation and begin the transition to the newly requested destination.

### Requirement 5: Dice Roll and Result Reveal Animation

**User Story:** As a Player, I want an engaging dice-roll and result reveal, so that the outcome feels exciting and clear.

#### Acceptance Criteria

1. WHEN a Round enters the ROLLING state, THE Game_Screen SHALL display the Dice_Animation continuously for the full 3-second duration of the ROLLING state.
2. WHEN the Mobile_Client receives the Dice_Result, THE Game_Screen SHALL reveal the three Gate symbols with a reveal animation that begins within 200 milliseconds of receipt and completes within 1500 milliseconds.
3. THE Game_Screen SHALL display three revealed dice symbols that match the server-provided Dice_Result exactly, where each revealed symbol is one of Bau, Cua, Tom, Ca, Ga, or Nai.
4. WHEN a Round enters the RESULT state, THE Game_Screen SHALL display the Player's net win/loss for the Round together with the revealed Dice_Result for the full 5-second duration of the RESULT state.
5. IF a Round transitions to the CANCELLED state while the Game_Screen is displaying the Dice_Animation or awaiting the Dice_Result, THEN THE Game_Screen SHALL stop the Dice_Animation and display an indication that the Round was cancelled and that accepted Bets were refunded.

### Requirement 6: Bet Chip and Balance Update Animations

**User Story:** As a Player, I want my bets and balance changes to animate, so that I get satisfying, clear feedback for every action.

#### Acceptance Criteria

1. WHEN a Player places a Bet that the Backend accepts, THE Game_Screen SHALL display the Chip_Animation moving to the targeted Gate and SHALL complete the Chip_Animation within 500 milliseconds.
2. WHEN the Wallet balance changes, THE Game_Screen SHALL play the Balance_Animation interpolating from the previously displayed balance to the new balance over a duration not exceeding 800 milliseconds, and SHALL display the exact new balance value when the Balance_Animation completes.
3. WHEN the Chip_Animation completes for an accepted Bet, THE Game_Screen SHALL display the accepted Bet amount on the targeted Gate.
4. IF the Backend rejects a Bet, THEN THE Game_Screen SHALL remove the optimistic Chip_Animation for that Bet, restore the displayed Wallet balance to the server-provided value, and display an error indication identifying the rejection reason.

### Requirement 7: Haptic and Sound Feedback Driven by Settings

**User Story:** As a Player, I want sound and vibration feedback I can control in Settings, so that the game feels alive but respects my preferences.

#### Acceptance Criteria

1. WHERE sound is enabled in Settings, WHEN a Player places a Bet, wins a Round, or loses a Round, THE Mobile_Client SHALL begin playing the sound effect corresponding to that event within 150 milliseconds of the event occurring.
2. WHERE sound is enabled in Settings, WHEN two or more feedback-triggering events occur within 150 milliseconds of each other, THE Mobile_Client SHALL play the sound effect for each event such that each event's sound is audibly initiated.
3. WHERE sound is disabled in Settings, WHEN a Player places a Bet, wins a Round, or loses a Round, THE Mobile_Client SHALL suppress the corresponding game sound effect so that no game sound effect is emitted.
4. WHERE vibration is enabled in Settings, WHEN a Player places a Bet or a Round result is revealed, THE Mobile_Client SHALL trigger haptic feedback within 150 milliseconds of the event occurring.
5. WHERE vibration is disabled in Settings, WHEN a Player places a Bet or a Round result is revealed, THE Mobile_Client SHALL suppress haptic feedback so that no vibration is produced.
6. IF vibration is enabled in Settings and the device hardware does not support haptic feedback, THEN THE Mobile_Client SHALL suppress haptic feedback and continue normal operation without producing an error or interrupting gameplay.
7. WHEN a Player changes the sound or vibration setting, THE Mobile_Client SHALL apply the new setting to the next feedback-triggering event after the change is saved.

### Requirement 8: Consistent Room Player Count

**User Story:** As a Player, I want the player count shown in the room list to match the count shown inside the room, so that the displayed numbers are trustworthy.

#### Acceptance Criteria

1. THE Backend SHALL derive every Player_Count from the single Presence_Source and SHALL NOT derive Player_Count from live socket connections or any other store.
2. WHEN the room list reports a Player_Count and the Realtime_Gateway broadcasts a Player_Count for the same Room from the same Presence_Source state, THE Backend SHALL produce identical integer Player_Count values.
3. WHEN a Player joins a Room, THE Backend SHALL update the Presence_Source and SHALL broadcast the recomputed Player_Count to all members of the Room within 500 milliseconds.
4. WHEN a Player leaves a Room, THE Backend SHALL update the Presence_Source and SHALL broadcast the recomputed Player_Count to all members of the Room within 500 milliseconds.
5. WHEN a Player remains disconnected beyond the reconnect grace period of 30 to 60 seconds, THE Backend SHALL update the Presence_Source and SHALL broadcast the recomputed Player_Count to all members of the Room within 500 milliseconds.
6. THE Backend SHALL count only Players whose Presence_Source status is CONNECTED toward the Player_Count, SHALL exclude Players whose status is DISCONNECTED, and SHALL never produce a Player_Count below zero.
7. IF the Presence_Source is unavailable when a Player_Count is requested, THEN THE Backend SHALL return an error response and SHALL NOT fall back to live socket connections or any other source.

### Requirement 9: Correct Bet-to-Transaction Linkage

**User Story:** As a platform owner, I want each bet debit transaction linked to exactly the bet that caused it, so that the ledger stays correct even when a player bets rapidly.

#### Acceptance Criteria

1. WHEN a Bet is accepted, THE Game_Engine SHALL record the Bet and its corresponding BET_DEBIT Wallet_Transaction within a single atomic database transaction such that either both records are committed together or neither is committed.
2. WHEN a BET_DEBIT Wallet_Transaction is recorded, THE Wallet_Service SHALL set its reference type to BET and its reference identifier to the identifier of the exact Bet that produced it, and SHALL create exactly one BET_DEBIT Wallet_Transaction per accepted Bet.
3. WHEN a Player places two or more Bets within the same Round concurrently or in immediate succession with no minimum interval between requests, THE Backend SHALL ensure each BET_DEBIT Wallet_Transaction references its own originating Bet and references no other Bet.
4. THE Backend SHALL ensure that, after a Bet is accepted, the Bet has exactly one associated BET_DEBIT Wallet_Transaction whose reference identifier is non-null and equals that Bet's identifier.
5. IF the atomic database transaction recording a Bet and its BET_DEBIT Wallet_Transaction cannot be committed, THEN THE Game_Engine SHALL roll back both records, SHALL NOT change the Player's Wallet balance, SHALL leave no BET_DEBIT Wallet_Transaction persisted for that Bet, and SHALL return an error response indicating the Bet was not accepted.

### Requirement 10: Efficient Round Settlement

**User Story:** As a Player in a busy room, I want results to settle quickly even with many players, so that payouts and the next round are not delayed.

#### Acceptance Criteria

1. WHEN a Round is settled, THE Game_Engine SHALL retrieve all participant Wallet records for that Round using at most one batched retrieval operation rather than one retrieval operation per participant.
2. WHEN a Round with between 1 and 100 participants is settled while no more than 10 Rounds are being settled concurrently, THE Game_Engine SHALL complete settlement within 1000 milliseconds measured from the start of settlement to the persistence of all Bet debits and Payout credits.
3. THE Game_Engine SHALL perform all Bet debits and Payout credits for a Round within a single database transaction so that a Wallet balance never reflects a partially settled Round.
4. IF the settlement transaction for a Round fails before commit, THEN THE Game_Engine SHALL roll back all Bet debits and Payout credits for that Round so that every participant Wallet balance is preserved at its pre-settlement value, and SHALL surface an error indicating that settlement did not complete.
5. WHEN a Round is settled, THE Game_Engine SHALL produce settled balances and Payout amounts identical to those produced by per-participant sequential settlement of the same Bets and Dice_Result, regardless of the batching strategy used.

### Requirement 11: Restricted Cross-Origin Access in Production

**User Story:** As a platform owner, I want cross-origin access restricted in production, so that only approved clients can reach the API and realtime gateway.

#### Acceptance Criteria

1. WHERE the Backend runs in a Production_Environment, WHEN an HTTP request carries an Origin, THE Backend SHALL permit the cross-origin request only if the Origin exactly matches an entry in the Origin_Allowlist.
2. WHERE the Backend runs in a Production_Environment, WHEN a Socket.io connection is attempted, THE Realtime_Gateway SHALL permit the connection only if the connection Origin exactly matches an entry in the Origin_Allowlist.
3. THE Backend SHALL read the Origin_Allowlist from environment variables at startup.
4. IF an HTTP request originates from an Origin absent from the Origin_Allowlist while the Backend runs in a Production_Environment, THEN THE Backend SHALL reject the cross-origin request, SHALL NOT return application data in the response, and SHALL indicate that the cross-origin request was denied.
5. IF a Socket.io connection is attempted from an Origin absent from the Origin_Allowlist while the Backend runs in a Production_Environment, THEN THE Realtime_Gateway SHALL reject the connection, SHALL NOT establish the realtime session, and SHALL indicate a connection denial to the client.
6. IF the Origin_Allowlist is empty or unset while the Backend runs in a Production_Environment, THEN THE Backend SHALL reject all cross-origin HTTP requests and THE Realtime_Gateway SHALL reject all cross-origin Socket.io connections.

### Requirement 12: Realtime Performance Targets

**User Story:** As a Player, I want game events to arrive promptly, so that gameplay feels truly realtime.

#### Acceptance Criteria

1. WHEN a Round changes Round_State, THE Realtime_Gateway SHALL emit the state-change broadcast to all Room members, measured at the Backend from the instant the Round_State change is committed to the instant the broadcast is emitted, within 500 milliseconds for at least 95 percent of state changes and within 1000 milliseconds for 100 percent of state changes.
2. WHEN a Player places a Bet WHILE a Room has up to 100 concurrent connected Players, THE Game_Engine SHALL return an accept or reject response, measured at the Backend from the instant the Bet request is received to the instant the response is emitted, within 300 milliseconds for at least 95 percent of Bet requests and within 600 milliseconds for 100 percent of Bet requests.
3. WHEN a Round enters the RESULT state, THE Realtime_Gateway SHALL emit the Dice_Result broadcast to all Room members, measured at the Backend from the instant the RESULT state is entered to the instant the broadcast is emitted, within 500 milliseconds for at least 95 percent of RESULT-state entries and within 1000 milliseconds for 100 percent of RESULT-state entries.
4. IF the Realtime_Gateway cannot emit a state-change or Dice_Result broadcast within 1000 milliseconds of the triggering event, THEN THE Realtime_Gateway SHALL record a performance-threshold-exceeded event identifying the affected Room and Round.

### Requirement 13: Documentation Accuracy

**User Story:** As a developer on this project, I want the task checklist to reflect the real implementation, so that I can trust it when planning further work.

#### Acceptance Criteria

1. WHEN the documentation accuracy review is performed, THE Project_Documentation SHALL assign each task checklist item an implementation status value of exactly one of "completed" or "not completed", such that no checklist item is left without a status.
2. WHEN a checklist item's full described behavior is present in the `server/` or `app/` source code, THE Project_Documentation SHALL mark that checklist item as completed.
3. IF a checklist item's described behavior is entirely absent from both the `server/` and `app/` source code, THEN THE Project_Documentation SHALL mark that checklist item as not completed.
4. IF a checklist item's described behavior is only partially present in the `server/` and `app/` source code, THEN THE Project_Documentation SHALL mark that checklist item as not completed and SHALL record an annotation identifying the sub-behaviors that remain unimplemented.

## Assumptions and Open Questions

1. **Virtual-coin-only scope vs. PayOS deposit module (open question).** The base requirements state the product uses Virtual_Coins only with no real-money deposit, withdrawal, or purchase, but the codebase includes a `deposit/` module integrated with PayOS for real-money payments. This contradiction is **not resolved by this spec**. This enhancement assumes the deposit module is left unchanged and out of scope. The product owner must clarify whether real-money deposits are an intended feature (requiring the base requirement to be updated) or an out-of-scope module to be removed. No deposit behavior is added, removed, or modified under this spec.
2. **Splash current behavior.** The current `SplashViewModel` checks only for the presence of a stored Access_Token, not its validity or expiry. Requirement 1 refines this to validate the token and handle refresh.
3. **Presence as the single source of truth.** Requirement 8 assumes Redis presence records are adopted as the single Presence_Source for Player_Count, replacing the live-socket count used by the realtime gateway helper. If a different single source is preferred, Requirement 8 should be revisited.
4. **Performance targets** in Requirements 10 and 12 reuse the budgets from the base spec's non-functional requirements and are assumed unchanged.
