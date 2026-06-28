# Technical Research Template — Liberty Bikes Bot

**Instructions**: Decisions 1, 2, and 5 are pre-filled — they are the same for every Liberty Bikes bot.
Fill in Decisions 3 and 4 for your specific strategy before writing any code.

---

## Decision 1: Bot Interface Contract ✅ PRE-FILLED

### Research Question
How does the bot integrate with the Liberty Bikes game engine?

### Findings

The engine calls `processAiMove(GameTick)` on your `AILogic` class every 50 ms.
The method must return one of `DIRECTION.UP`, `DIRECTION.DOWN`, `DIRECTION.LEFT`, `DIRECTION.RIGHT`.

**`GameTick` provides:**
- `List<Obstacle> obstacles` — fixed obstacles (walls, map features)
- `List<MovingObstacle> movingObstacles` — moving obstacles (redrawn each tick)
- `List<Player> players` — all players including your bot; each has `id`, `alive`, `x`, `y`, `width`, `height`, `direction`

**Your bot's position:**
- Find yourself with `myPlayerId.equals(p.id)` in the players list
- Your center cell is `p.x + 1`, `p.y + 1` (top-left of 3×3 body + 1)

**Trail tracking:**
- Trails are NOT in the game tick — you must maintain `gameBoard` yourself
- `updateBoard(gameTick)` in `AILogic.java` handles this; call it at the top of `processAiMove`

**Timeout:**
- If your method doesn't return within 50 ms the engine continues with the last direction
- Design your algorithm to finish in < 30 ms on average to leave a safe buffer

### Decision
**Entry point is `processAiMove(GameTick)` in `AILogic.java`. Use `updateBoard()` first, then run your strategy.**

---

## Decision 2: Board State Representation ✅ PRE-FILLED

### Research Question
How is the game board stored and kept up to date?

### Findings

`AILogic` maintains a `GAME_SLOT[][] gameBoard` array of size `[120][120]`.

**Indexing:** `gameBoard[x][y]` — column first, row second. `x` is horizontal, `y` is vertical.

**Cell values (`GAME_SLOT` enum):**

| Value | Meaning |
|-------|---------|
| `OPEN` | Empty — safe to enter |
| `FIXED_OBSTACLE` | Wall or map feature — permanent, never changes |
| `MOVING_OBSTACLE` | Moving hazard — redrawn every tick |
| `PLAYER` | A live player's body (3×3 minus center) |
| `PLAYER_TRAIL` | A trail cell left by any player |

**Update cycle (handled by `updateBoard()` each tick):**
1. Fixed obstacles written once on first tick, never erased
2. `MOVING_OBSTACLE` and `PLAYER` cells cleared at the start of each tick
3. Moving obstacles redrawn
4. All players redrawn; your `currentX` / `currentY` updated to your new center

**Board access pattern for move validation:**
```java
// Safe position check — use this in your strategy
private boolean isValidPosition(int x, int y) {
    if (x < 0 || x >= BOARD_SIZE || y < 0 || y >= BOARD_SIZE) return false;
    return gameBoard[x][y] == GAME_SLOT.OPEN;
}
```

**Pre-allocation:** `gameBoard` is allocated once in the constructor and reused every tick — no GC pressure from the board itself.

### Decision
**Use `gameBoard[x][y]` directly. Call `isValidPosition(x, y)` before any move. Never allocate a new board array per tick.**

---

## Decision 3: Move Selection Algorithm — {{FILL IN FOR YOUR STRATEGY}}

### Research Question
How should the bot evaluate and choose between the three valid directions each tick?

### Options to consider

| Algorithm | Pros | Cons | Best for |
|-----------|------|------|----------|
| Linear scan (count open cells in a straight line) | Very fast < 1 ms | Blind to dead ends | Simple/balanced bots |
| Flood fill (BFS — count all reachable cells) | Detects trapped regions | ~5–15 ms on full board | Defensive/survival bots |
| Weighted scoring (combine multiple factors) | Tunable behavior | More code to maintain | Aggressive/balanced bots |
| Lookahead simulation (simulate N moves ahead) | Predicts consequences | Exponential with depth | Any bot needing foresight |

### Decision

**Algorithm chosen:** {{e.g. Weighted scoring with flood fill space component}}

**Rationale:** {{Why this algorithm fits the strategy}}

**Lookahead depth:** {{e.g. 3 moves, 15 cells, unlimited to obstacle}}

**Directions evaluated:** {{e.g. all 3 non-reverse directions every tick}}

---

## Decision 4: Scoring Weights — {{FILL IN FOR YOUR STRATEGY}}

### Research Question
What factors drive the move decision and how are they weighted?

### Factors to consider

| Factor | Defensive weight | Aggressive weight | Notes |
|--------|-----------------|-------------------|-------|
| Reachable open space (flood fill) | High (0.5–0.6) | Low (0.2–0.3) | Primary survival signal |
| Corridor depth (straight-line lookahead) | Medium (0.2–0.3) | Low (0.1–0.2) | Detects dead ends |
| Opponent distance (farther = safer) | High (0.1–0.2) | Inverted: closer = higher | Threat or engagement |
| Center proximity | Low (0.0–0.1) | Medium (0.2–0.3) | Territory control |
| Blocking potential | None | High (0.2–0.4) | Cuts off opponent exits |
| Exit count at candidate cell | Medium (trap check) | Low | Quick dead-end filter |

### Decision

**Factors used:** {{list the factors your strategy uses}}

**Weights:** {{e.g. Space=0.6, Safety=0.3, ThreatDistance=0.1 — must sum to 1.0}}

**Rationale:** {{Why these weights fit the strategy goal}}

**Logging:** Each move decision should print its chosen direction and final score for debugging (FR-007 in any spec).

---

## Decision 5: Performance Strategy ✅ PRE-FILLED

### Research Question
How do we guarantee decisions finish within 50 ms?

### Findings

**Known costs on a 120×120 board:**

| Operation | Typical cost |
|-----------|-------------|
| `isValidPosition` check | < 0.01 ms |
| Linear scan (one direction, stop at obstacle) | < 0.1 ms |
| Flood fill BFS (iterative, full open board) | 5–15 ms |
| Recursive flood fill (full open board) | Risk of StackOverflowError — avoid |
| Evaluating all 3 directions with flood fill | 15–45 ms |

**Rules that must be followed:**

1. **Use iterative BFS for flood fill, never recursion.**
   A 120×120 board has 14,400 cells. Recursive DFS will overflow the Java stack.

2. **Pre-allocate the BFS queue array once per evaluation call, not per tick.**
   `int[] queue = new int[BOARD_SIZE * BOARD_SIZE * 2]` — encodes x,y as interleaved pairs.

3. **Exit early when a direction is immediately blocked.**
   Skip `isValidPosition` failures before any expensive scoring.

4. **Do not allocate objects in the scoring hot path.**
   Use primitive `int` / `double` locals. Avoid `new`, `ArrayList`, boxing.

5. **Cap lookahead depth** if using simulation: 3–5 moves is the practical limit at 50 ms.

6. **Budget:** Target < 30 ms average (leaves 20 ms margin for JVM variance and GC).

### Decision
**Iterative BFS for any flood fill. Pre-allocate arrays. Exit-early on blocked directions. No object allocation in hot path. Target < 30 ms average.**

---

## Technology Stack (Fixed for All Bots)

| Component | Technology |
|-----------|-----------|
| Language | Java 8+ |
| Game engine integration | WebSocket (`AIWebSocket.java`) |
| Build | Gradle |
| Server | Open Liberty (MicroProfile) |
| Logging | `System.out.println` or SLF4J/Logback |
