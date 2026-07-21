# Liberty Bikes AI Starter — Full Walkthrough 🤖🏍️

This guide walks you through every file in the repo and shows you exactly how to use Bob to build, inject, and register a custom AI bot — step by step.

---

## Table of Contents

1. [Repo Overview — What Every File Does](#1-repo-overview--what-every-file-does)
2. [Step 1 — Write Your Bot Spec with Bob](#2-step-1--write-your-bot-spec-with-bob)
3. [Step 2 — Ask Bob to Generate and Inject Code](#3-step-2--ask-bob-to-generate-and-inject-code)
4. [Step 3 — Register and Run Your Bot](#4-step-3--register-and-run-your-bot)
5. [Step 4 — Watch, Iterate, Improve](#5-step-4--watch-iterate-improve)
6. [Reference — AILogic.java Structure](#6-reference--ailogicjava-structure)
7. [Reference — Game Rules and Data Model](#7-reference--game-rules-and-data-model)
8. [Troubleshooting](#8-troubleshooting)

---

## 1. Repo Overview — What Every File Does

### Files you actively work with

| File | What it is | What you do with it |
|------|-----------|---------------------|
| `liberty-bikes-ai/bot-spec.md` | Plain-English template for describing your bot's strategy | **Fill this in first.** Describe how your bot should behave — look-ahead distance, risk tolerance, obstacle avoidance, etc. |
| `liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java` | Your bot's decision-making code | **Bob edits this for you.** The `processAiMove()` method is called every 50 ms with the current game state; it must return a direction. |
| `liberty-bikes-ai/src/main/resources/META-INF/microprofile-config.properties` | Runtime configuration | **You set your player key and game server URL here.** |

### Reference files Bob reads when generating code

| File | What it contains |
|------|-----------------|
| `liberty-bikes-ai/docs/game-constitution.md` | Fixed rules of the game: board size, movement constraints, collision rules, hard limits every bot must obey |
| `liberty-bikes-ai/docs/data-model-reference.md` | Java class reference for `GameTick`, `Player`, `Obstacle`, `Position`, `Direction`, and the `gameBoard` array — the full API available inside `processAiMove()` |
| `SPEC-EXAMPLES.md` | Ready-made specification examples from simple to advanced — useful as inspiration and as prompts to share with Bob |

### Infrastructure files (no need to modify)

| File | What it does |
|------|-------------|
| `liberty-bikes-ai/src/main/java/org/libertybikes/ai/service/AIWebSocket.java` | Opens a WebSocket to the game service, receives game ticks, calls `processAiMove()`, and sends back the direction |
| `liberty-bikes-ai/src/main/java/org/libertybikes/ai/service/RegistrationBean.java` | Registers your bot with the party queue; automatically re-queues after each game ends |
| `liberty-bikes-ai/src/main/java/org/libertybikes/ai/service/StartupProcedure.java` | Kicks off registration automatically when the Liberty server starts |
| `liberty-bikes-ai/src/main/java/org/libertybikes/ai/service/AIConfiguration.java` | Reads `player_key` and `GAME_SERVICE_URL` from MicroProfile Config and exposes them to the rest of the service |
| `liberty-bikes-ai/src/main/java/org/libertybikes/ai/restclient/GameServiceClient.java` | MicroProfile REST Client interface used to call the game-service REST API |
| `liberty-bikes-ai/src/main/java/org/libertybikes/ai/model/` | POJOs for `GameTick`, `Player`, `Obstacle`, `Position`, `Direction` — deserialized from game-service JSON automatically |
| `liberty-bikes-ai/build.gradle` | Gradle build; runs the Liberty server on port 8083 |
| `liberty-bikes-ai/src/main/liberty/config/server.xml` | Liberty server feature list (CDI, JAX-RS, WebSocket, MicroProfile Config, etc.) |

---

## 2. Step 1 — Write Your Bot Spec with Bob

Before generating any code, you need a spec. The spec is a plain-English description of how you want your bot to behave. Bob uses it as the source of truth when writing `AILogic.java`.

### Open `liberty-bikes-ai/bot-spec.md`

The file is already a template with sections for:
- **Strategy type** — Defensive / Aggressive / Balanced / Custom
- **Look-ahead distance** — how many cells to scan ahead before deciding
- **Obstacle avoidance** — which obstacle types to avoid and what margins to keep
- **Risk tolerance** — how cautious or bold the bot should be
- **Advanced features** — opponent tracking, trap detection, special behaviors
- **Test scenarios** — what the bot should do in specific situations

**Fill it in yourself, or ask Bob to help you draft it.** Here are example prompts:

#### Prompt Bob to draft a spec from scratch

```
Bob, I want to build a defensive Liberty Bikes bot that focuses on survival. 
It should look at least 15 spaces ahead, prefer open areas, avoid tight corridors, 
and turn early when obstacles are nearby. Help me fill out bot-spec.md for this strategy.
```

#### Prompt Bob to refine a half-written spec

```
Bob, I've started filling in bot-spec.md. Please read it and suggest improvements — 
are there any missing edge cases, unclear thresholds, or contradictions I should fix 
before we generate code?
```

#### Prompt Bob for a more aggressive strategy

```
Bob, I want an aggressive bot that tries to cut off other players. 
It should look 12 spaces ahead, keep a 5-space safety margin, 
and prioritize trapping opponents when it has enough escape room (15+ spaces). 
Help me fill out bot-spec.md for this strategy.
```

Once `bot-spec.md` is filled in and you're happy with it, move to Step 2.

---

## 3. Step 2 — Ask Bob to Generate and Inject Code

With a spec in hand, ask Bob to read the spec alongside the supporting reference files and write the actual Java code.

### The core prompt

```
Bob, please read the following files and then implement the processAiMove() method 
in liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java:

- liberty-bikes-ai/bot-spec.md          (my strategy specification)
- liberty-bikes-ai/docs/game-constitution.md   (fixed game rules)
- liberty-bikes-ai/docs/data-model-reference.md (Java API reference)

Replace the TODO placeholder in processAiMove() with a full implementation 
that matches my spec. Add any necessary helper methods below the main method. 
Preserve everything outside the method body exactly as-is.
```

### What Bob will do

1. Parse your spec and extract: strategy type, look-ahead depth, safety margins, decision weights, special behaviors.
2. Generate a `processAiMove()` implementation that calls `updateBoard(gameTick)` first, then evaluates directions, then returns the chosen `DIRECTION`.
3. Add helper methods (e.g. `countOpenSpaces()`, `isSafe()`, `scoreDirection()`) below the main method.
4. Inject the code into `AILogic.java` without touching the constructor, fields, or core utility methods (`updateBoard`, `fill`).

### After Bob injects code — build and validate

```bash
cd liberty-bikes-ai
./gradlew war
```

If the build fails, paste the error output back to Bob:

```
Bob, the build failed with this error. Please fix AILogic.java:

[paste the error here]
```

Bob will diagnose and correct the issue. Repeat until `./gradlew war` succeeds with no errors.

---

## 4. Step 3 — Register and Run Your Bot

### Register your bot (if you haven't already)

1. Open the game UI at **http://localhost:12000** (or your hosted server URL).
2. Click **"Register Bot"**.
3. Enter a name and click **"Register Bot"** again.
4. Copy the player key.

### Add your key to config

Edit `liberty-bikes-ai/src/main/resources/META-INF/microprofile-config.properties`:

```properties
player_key=YOUR_PLAYER_KEY_HERE

# Use the hosted URL if connecting to a remote game server
GAME_SERVICE_URL/mp-rest/url=http://localhost:8080
```

### Start your bot

```bash
cd liberty-bikes-ai
./gradlew libertyRun
```

You should see log output like:

```
Attempting to register with game service...
Found party id: WDPW
Establishing SSE target at: http://localhost:8080/party/WDPW/queue?playerId=...
```

### Watch it play

1. Open **http://localhost:12000** in a browser.
2. Click **"Host Round"** — you should see your bot appear as a player.
3. Wait for the countdown and watch it go!

After each round ends, your bot automatically re-queues for the next one.

---

## 5. Step 4 — Watch, Iterate, Improve

Observe a few games and note what your bot does well or poorly, then tell Bob:

### If the bot crashes into walls

```
Bob, my bot keeps crashing into walls near the board boundary. 
It doesn't seem to be turning early enough. 
Please increase the boundary safety margin to 5 cells and 
make it treat board edges the same as fixed obstacles.
```

### If the bot is too cautious

```
Bob, my bot is too timid — it keeps turning unnecessarily even in wide open spaces. 
Reduce the minimum safe distance from 10 to 6 and lower the look-ahead to 12 spaces 
so it commits to paths more decisively.
```

### If the bot gets trapped in dead ends

```
Bob, my bot keeps getting cornered. Add a flood-fill check so that before choosing 
a direction it verifies the reachable space from that cell is at least 20 cells. 
If no direction passes the flood-fill threshold, choose the one with the highest reachable count.
```

### If the bot goes straight and dies immediately

```
Bob, the bot is just going straight and dying. It doesn't seem to be 
evaluating directions at all. Please re-read AILogic.java and fix processAiMove() 
so it actually checks forward, left, and right and picks the direction with the most open space.
```

Each iteration follows the same loop:
1. Describe the observed problem to Bob
2. Bob updates `AILogic.java`
3. Run `./gradlew war` to validate
4. Run `./gradlew libertyRun` and watch again

---

## 6. Reference — AILogic.java Structure

```java
public class AILogic {

    // ── Fields available in processAiMove() ──────────────────────────────
    private final GAME_SLOT[][] gameBoard;  // [x][y], 120×120, column-first
    private final String myPlayerId;        // your unique player ID
    private DIRECTION currentDirection;     // direction you are currently travelling
    private int currentX;                   // your center column (p.x + 1)
    private int currentY;                   // your center row    (p.y + 1)

    // ── Enums ─────────────────────────────────────────────────────────────
    enum DIRECTION { UP, DOWN, LEFT, RIGHT }
    enum GAME_SLOT { OPEN, FIXED_OBSTACLE, MOVING_OBSTACLE, PLAYER, PLAYER_TRAIL }

    // ── Entry point — Bob writes the body of this method ─────────────────
    public DIRECTION processAiMove(GameTick gameTick) {
        updateBoard(gameTick);   // always call this first — updates gameBoard, currentX, currentY
        // ... your strategy here ...
        return DIRECTION.RIGHT;  // replace with real logic
    }

    // ── Core utilities — do not modify ────────────────────────────────────
    private void updateBoard(GameTick currentBoard) { ... }
    private void fill(Obstacle o) { ... }
}
```

### Key rules for code Bob writes inside `processAiMove()`

| Rule | Detail |
|------|--------|
| Always call `updateBoard(gameTick)` first | It refreshes `gameBoard`, `currentX`, `currentY` |
| Never return the opposite of `currentDirection` | Going backward hits your own trail instantly |
| Always bounds-check before `gameBoard[x][y]` | `0 ≤ x < 120` and `0 ≤ y < 120` |
| Return within 50 ms | The game engine uses your last direction if you miss the window |
| Fallback direction | If all three non-reverse options are blocked, return `currentDirection` |

---

## 7. Reference — Game Rules and Data Model

Full details are in the dedicated reference files:

- **[`liberty-bikes-ai/docs/game-constitution.md`](liberty-bikes-ai/docs/game-constitution.md)** — board layout, player mechanics, obstacle types, tick format, all hard constraints
- **[`liberty-bikes-ai/docs/data-model-reference.md`](liberty-bikes-ai/docs/data-model-reference.md)** — `GameTick`, `Obstacle`, `Player`, `Position`, `Direction` Java class API, `gameBoard` update order, safe-move check snippet

**Quick facts:**

| Property | Value |
|----------|-------|
| Board size | 120 × 120 cells |
| Bot body | 3 × 3 cells (top-left corner at `x, y`; centre at `x+1, y+1`) |
| Tick interval | 50 ms |
| Trail | Left at the centre cell every tick; persists for the entire game |
| `gameBoard` index | `[column][row]` — x first, y second |
| Win condition | Last player with `alive == true` |

---

## 8. Troubleshooting

### Bot won't connect to the game server
- Confirm the game server is running (`./gradlew start` from the `liberty-bikes` repo)
- Confirm `GAME_SERVICE_URL/mp-rest/url` matches the server address
- Check `messages.log` for the exact error

### `player_key` missing or invalid
- Re-register at `http://localhost:12000` → "Register Bot"
- Paste the new key into `microprofile-config.properties`
- Restart with `./gradlew libertyStop libertyRun`

### Build fails after Bob injects code
- Copy the full error from the terminal and give it to Bob: _"The build failed with this error — please fix AILogic.java: [error]"_
- Common issues: unclosed braces, missing imports, wrong method signature

### Bot appears in the game but drives straight and crashes
- `processAiMove()` is still returning `currentDirection` without evaluating moves
- Tell Bob: _"The bot is just going straight. Please re-read AILogic.java and confirm the decision logic is actually being executed."_

### Hot reload isn't picking up changes
```bash
./gradlew war           # force recompile
# or
./gradlew libertyStop libertyRun   # full restart
```

### Viewing logs live
```bash
tail -f liberty-bikes-ai/build/wlp/usr/servers/ai-service/logs/messages.log
```
