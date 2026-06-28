# Data Model Reference — Liberty Bikes Bot

**Instructions**: All game-level entities below are fixed — they reflect the actual Java classes in
`src/main/java/org/libertybikes/ai/model/` and the `AILogic` board representation.
They are the same for every bot. Do not change them per strategy.

Only the sections marked **{{FILL IN FOR YOUR STRATEGY}}** need to be completed for each new bot.

---

## Game-Level Entities (Fixed — Same for Every Bot)

### GameTick

Delivered by the engine every 50 ms. The sole input to `processAiMove()`.

```java
public class GameTick {
    public List<MovingObstacle> movingObstacles;  // redrawn each tick
    public List<Obstacle>       obstacles;         // fixed obstacles (walls)
    public List<Player>         players;           // all players, alive or dead
}
```

**Rules:**
- Always check `gameTick != null` and all three lists non-null before use
- Players list includes your own bot; find yourself by `myPlayerId.equals(p.id)`
- Dead players (`p.alive == false`) still appear in the list — skip them for movement logic

---

### Obstacle

Base class for all physical objects on the board.

```java
public class Obstacle {
    public int x;       // top-left column of the rectangle
    public int y;       // top-left row of the rectangle
    public int width;   // number of columns occupied
    public int height;  // number of rows occupied

    public static class MovingObstacle extends Obstacle {}
}
```

**Occupied cells:** all `(x + w, y + h)` for `0 ≤ w < width`, `0 ≤ h < height`.

---

### Player

Extends `Obstacle`. Represents one bike on the board.

```java
public class Player extends Obstacle {
    public String    id;         // unique player identifier
    public String    status;     // e.g. "Alive", "Dead"
    public boolean   alive;      // false once eliminated
    public DIRECTION direction;  // last move direction
    // x, y, width=3, height=3 inherited from Obstacle
}
```

**Key facts:**
- Body is always 3×3 cells: top-left corner at `(x, y)`, so cells `(x..x+2, y..y+2)`
- **Center cell** is `(x+1, y+1)` — this is where the trail is deposited each tick
- `currentX = p.x + 1`, `currentY = p.y + 1` in `AILogic` tracks your own center

---

### Position (utility class)

Immutable coordinate helper already in the project.

```java
public final class Position {
    // Construction
    new Position(int x, int y)

    // Reading
    int getX()
    int getY()

    // Movement
    Position move(Direction direction)          // returns new Position

    // Distance
    int manhattanDistance(Position other)       // |Δx| + |Δy|
    int distanceToCenter(int width, int height) // Manhattan to board center

    // Validation
    boolean isValid(int width, int height)      // 0 ≤ x < width, 0 ≤ y < height
    boolean isOnEdge(int width, int height)     // x==0 || x==width-1 || y==0 || y==height-1
}
```

---

### Direction (utility enum)

```java
public enum Direction {
    UP   (0, -1),
    DOWN (0,  1),
    LEFT (-1, 0),
    RIGHT(1,  0);

    int getDx()                         // column delta
    int getDy()                         // row delta
    Direction opposite()                // UP↔DOWN, LEFT↔RIGHT
    List<Direction> perpendicular()     // the two 90° turns
}
```

**Critical:** Never return the opposite of `currentDirection` — that hits your own trail instantly.

---

### AILogic Board (`gameBoard[x][y]`)

The internal 120×120 grid maintained by `AILogic`. Always indexed `[column][row]`.

```
OPEN            — safe to enter
FIXED_OBSTACLE  — wall or map feature; written once, never changes
MOVING_OBSTACLE — moving hazard; cleared and redrawn each tick
PLAYER          — a live player's body cells (except center)
PLAYER_TRAIL    — any trail cell; persists for the entire game
```

**Update order each tick (inside `updateBoard()`):**
1. Fixed obstacles written on first tick only
2. `MOVING_OBSTACLE` and `PLAYER` cells reset to `OPEN`
3. Moving obstacles redrawn
4. All players redrawn (trail cells preserved under body)

**Safe-move check (copy into your strategy):**
```java
private boolean isValidPosition(int x, int y) {
    if (x < 0 || x >= BOARD_SIZE || y < 0 || y >= BOARD_SIZE) return false;
    return gameBoard[x][y] == GAME_SLOT.OPEN;
}
```

---

## Strategy-Level Entities — {{FILL IN FOR YOUR STRATEGY}}

These vary by bot. Define them in your strategy's own `data-model.md`.

### Move (score container)

Define what scores your bot computes per candidate direction.

```
Fields to define:
- DIRECTION direction
- double <primaryScoreName>    // e.g. spaceScore, aggressionScore
- double <secondaryScoreName>  // e.g. safetyScore, riskScore
- double finalScore            // weighted combination
- String reasoning             // human-readable log string (required for FR-007)
```

**Weighting formula (fill in your weights, must sum to 1.0):**
```
finalScore = (primaryScore × ??) + (secondaryScore × ??) + ...
```

---

### OpponentModel (optional — needed if your strategy tracks opponents)

Define what information your bot records about each opponent per tick.

```
Fields to define:
- String  playerId
- int     centerX, centerY     // p.x + 1, p.y + 1
- int     estimatedSpace        // flood fill from their position
- boolean isVulnerable          // e.g. reachableSpace < threshold
- double  threatLevel           // 0–100 score for how dangerous they are to you
```

---

### SafetyThresholds (constants — define for your strategy)

```
MIN_SAFE_SPACE    = ??   // flood-fill cells below this = trap penalty (e.g. 10)
LOOKAHEAD_DEPTH   = ??   // steps to check in corridor lookahead (e.g. 15)
TRAP_PENALTY      = ??   // score subtracted when space < MIN_SAFE_SPACE (e.g. -50)
SAFETY_MARGIN     = ??   // minimum exit count before a cell is considered risky (e.g. 2)
```
