# Liberty Bikes AI Bot Specification

> **Instructions:** This specification describes the current bot behavior. The bot uses a relative direction strategy (forward, left, right) rather than absolute directions.

---

## Bot Identity

- **Name:** PathFinder
- **Strategy Type:** Balanced
  - Options: `Defensive`, `Aggressive`, `Balanced`, `Custom`
- **Version:** 3.0.0
- **Author:** Liberty Bikes AI Team

---

## Core Behavior

### Decision Making Strategy

**High-Level Approach:**
The bot uses a **relative direction strategy** - it evaluates three directions relative to its current heading:
1. **Forward** - Continue in the current direction
2. **Left** - Turn 90° left from current direction
3. **Right** - Turn 90° right from current direction

The bot does NOT go backwards (180° turn), which prevents immediate self-collision with its own trail.

**⚠️ CRITICAL: Only THREE directions are evaluated, NOT four. Evaluating all four directions (including backward) would cause immediate collision with the bot's own trail.**

**Critical Implementation Requirements:**
1. MUST evaluate forward, left, and right directions every tick
2. MUST count consecutive open spaces in each direction
3. MUST choose the direction with the most open space
4. MUST account for 3x3 bot size when checking spaces
5. MUST properly track player trails on the game board

**Decision Frequency:**
Evaluate and potentially change direction every game tick (50ms).

**Tie-Breaking:**
If multiple directions have equal open space, prefer forward direction to maintain momentum. If forward is not among the tied options, prefer left over right.

---

## Look-Ahead Configuration

### Scanning Parameters

- **Look-Ahead Distance:** Unlimited (scan until obstacle)
  - Scans in each direction until hitting an obstacle, trail, or boundary
  - Counts all consecutive open spaces
  - More accurate than fixed-distance scanning

- **Directions to Evaluate:** THREE (Forward, Left, Right relative to current direction)
  - Never evaluates backward direction (prevents immediate trail collision)
  - Relative directions adapt as bot turns

- **Scan Method:** Linear projection with 3x3 bot size awareness
  - Start from bot's center position + 2 spaces in scan direction
  - Check 3 parallel lines (for 3x3 bot width)
  - Count consecutive open spaces
  - Stop when any of the 3 lines hits an obstacle

### Evaluation Criteria

**Primary Factor (100% weight):** Open space count
- Count consecutive open spaces in each direction
- Direction with MOST spaces wins
- Simple and effective: more space = safer path

**Tie-Breaking Priority:**
1. Forward direction (maintain momentum)
2. Left direction (arbitrary choice)
3. Right direction (last resort)

---

## Obstacle Avoidance

### Obstacle Types to Avoid

- ✅ Fixed obstacles (walls, map boundaries)
- ✅ Moving obstacles
- ✅ Player trails (including own trail)
- ✅ Other players (3x3 bodies)
- ✅ Board boundaries

### Safety Checks

**Bot Size Awareness:**
The `freeSlots()` method checks 3 parallel lines to account for the 3x3 bot size:
- Center line in scan direction
- One line offset perpendicular to scan direction (+1)
- One line offset perpendicular to scan direction (-1)

**Boundary Margins:**
Scans start at position + 2 spaces to avoid immediate boundary issues.

**Trail Tracking:**
Player trails are properly marked on the game board as `PLAYER_TRAIL` and treated as obstacles.

### Edge Cases and Known Issues

**⚠️ CRITICAL EDGE CASES:**

1. **Boundary Checking Bug:**
   - Current implementation: `x > 0 && y > 0` (line 147 in AILogic.java)
   - **PROBLEM:** This allows negative indices when checking offsets
   - **ISSUE:** When `x=0` or `y=0`, checking `x + (-1 * xOffset)` or `y + (-1 * yOffset)` can access index -1
   - **FIX NEEDED:** Must check `x >= 1 && y >= 1` to prevent array index out of bounds
   - **IMPACT:** Bot can crash when near board edges (x=0 or y=0)

2. **Upper Boundary Checking Bug:**
   - Current implementation: `x < BOARD_SIZE && y < BOARD_SIZE` (line 146)
   - **PROBLEM:** This allows index 119 but doesn't account for +1 offset
   - **ISSUE:** When `x=119` or `y=119`, checking `x + xOffset` or `y + yOffset` can access index 120 (out of bounds)
   - **FIX NEEDED:** Must check `x < BOARD_SIZE - 1 && y < BOARD_SIZE - 1`
   - **IMPACT:** Bot can crash when near board edges (x=119 or y=119)

3. **Corner Cases:**
   - Bot starting in corners (0,0), (119,0), (0,119), (119,119)
   - Bot approaching corners from any direction
   - **RISK:** Both boundary bugs compound in corners, making crashes highly likely

4. **Edge Cases:**
   - Bot at x=0 or x=119 (left/right edges)
   - Bot at y=0 or y=119 (top/bottom edges)
   - **RISK:** Single boundary bug can cause crash

5. **Offset Calculation Edge Cases:**
   - When looking UP/DOWN: xOffset=1, yOffset=0
   - When looking LEFT/RIGHT: xOffset=0, yOffset=1
   - Must verify all three parallel lines (center, +offset, -offset) are within bounds
   - **CURRENT BUG:** Only checks center position bounds, not offset positions

6. **Initial Position Edge Case:**
   - Bot starts at position + 2 spaces in scan direction
   - If bot is at x=0 and looking left, starts at x=-2 (invalid)
   - If bot is at x=119 and looking right, starts at x=121 (invalid)
   - **MITIGATION:** Starting at +2 helps but doesn't fully prevent boundary issues

**Correct Boundary Check Formula:**
```java
while (x >= 1 && y >= 1 &&
       x < BOARD_SIZE - 1 && y < BOARD_SIZE - 1 &&
       gameBoard[x][y] == GAME_SLOT.OPEN &&
       gameBoard[x + xOffset][y + yOffset] == GAME_SLOT.OPEN &&
       gameBoard[x + (-1 * xOffset)][y + (-1 * yOffset)] == GAME_SLOT.OPEN)
```

This ensures:
- `x - 1 >= 0` (when checking `x + (-1 * xOffset)`)
- `y - 1 >= 0` (when checking `y + (-1 * yOffset)`)
- `x + 1 < BOARD_SIZE` (when checking `x + xOffset`)
- `y + 1 < BOARD_SIZE` (when checking `y + yOffset`)

---

## Risk Assessment

### Risk Tolerance

- **Level:** Medium
  - Balanced between exploration and safety
  - Prefers forward momentum when safe
  - Will turn when necessary

### Safety Margins

- **Minimum Safe Distance:** 0 spaces (will take any open path)
  - Bot will choose the best available option even in tight spaces
  - Counts all available space, no minimum threshold

- **Emergency Threshold:** 0 spaces
  - If all paths blocked, maintains current direction (game over scenario)

### Fallback Behavior

**When All Paths Blocked:**
Continue in current direction (inevitable collision).

**When Stuck in Corner:**
The relative direction strategy naturally finds escape routes by evaluating left and right turns.

---

## Advanced Features

### Path Scoring Algorithm

**Simplified Scoring Formula:**
```
score = consecutiveOpenSpaces
```

Where:
- `consecutiveOpenSpaces`: Number of consecutive open spaces found by scanning

**Algorithm Steps:**
1. For each relative direction (forward, left, right):
   - Calculate absolute direction based on current heading
   - Start scan at current position + 2 spaces in that direction
   - Check 3 parallel lines (for 3x3 bot width)
   - Count consecutive spaces where all 3 lines are open
   - Stop when any line hits obstacle, trail, or boundary
2. Choose direction with highest space count
3. On tie, prefer: forward > left > right

### Helper Methods

**`getLeftDirection(DIRECTION current)`**
- Returns the direction 90° left of current direction
- UP → LEFT, LEFT → DOWN, DOWN → RIGHT, RIGHT → UP

**`getRightDirection(DIRECTION current)`**
- Returns the direction 90° right of current direction  
- UP → RIGHT, RIGHT → DOWN, DOWN → LEFT, LEFT → UP

**`freeSlots(DIRECTION lookingDirection)`**
- Counts consecutive open spaces in a direction
- Checks 3 parallel lines for 3x3 bot size
- Returns count of safe positions

### Opponent Tracking

**Enabled:** No
- Bot focuses on space maximization
- Does not predict opponent movements

### Trap Detection

**Enabled:** No
- Bot uses greedy space-counting approach
- Does not look ahead for dead ends beyond immediate obstacles

---

## Performance Constraints

### Execution Limits

- **Max Execution Time:** 50ms per tick
  - Current implementation is very fast (<1ms typical)
  - Simple linear scanning is efficient

- **Look-Ahead Limit:** Unlimited (scans to obstacle)
  - Efficient because it stops at first obstacle
  - Typical scan distance: 20-60 spaces

### Optimization Priorities

1. **Early termination:** Stop scanning when obstacle found
2. **Boundary checks first:** Validate bounds before checking board state
3. **Minimal object creation:** Reuses game board array

---

## Expected Behaviors

### Test Scenarios

**Scenario 1: Open Field**
- **Setup:** Bot in center of empty board
- **Expected:** Continue forward, occasionally turn when space is equal
- **Success Criteria:** Smooth movement, minimal direction changes

**Scenario 2: Corner Start**
- **Setup:** Bot starts in corner
- **Expected:** Quickly turn toward open space
- **Success Criteria:** Escape corner within 3 ticks

**Scenario 3: Narrow Corridor**
- **Setup:** Bot in corridor with limited options
- **Expected:** Navigate corridor, turn at end
- **Success Criteria:** Follow corridor without hitting walls

**Scenario 4: Approaching Own Trail**
- **Setup:** Bot heading toward its own trail
- **Expected:** Turn left or right to avoid trail
- **Success Criteria:** No self-collision

**Scenario 5: All Paths Limited**
- **Setup:** All directions have some obstacles
- **Expected:** Choose direction with most space
- **Success Criteria:** Survive as long as possible

---

## Implementation Notes

### Key Design Decisions

**Why Relative Directions?**
- Prevents immediate backward movement (would hit own trail)
- More natural turning behavior
- Simpler logic than evaluating all 4 absolute directions

**Why No Backward Direction?**
- Bot always leaves a trail behind
- Going backward would immediately collide with own trail
- Three directions (forward, left, right) are sufficient

**Why Prefer Forward on Ties?**
- Maintains momentum
- Reduces unnecessary turning
- More predictable behavior

### Code Structure

- **Style:** Clear, well-commented code
- **Modularity:** Separate helper methods for direction calculation and space counting
- **Readability:** Descriptive variable names and logic flow

---

## Validation Checklist

Before deploying:

- [x] Strategy type is clearly defined
- [x] Look-ahead distance is specified
- [x] Obstacle avoidance rules are clear
- [x] Risk tolerance is set
- [x] Safety margins are defined
- [x] Expected behaviors are described
- [x] Performance constraints are acknowledged

---

## Change Log

### Version 3.0.0 (Current)
- **MAJOR CHANGE:** Switched to relative direction strategy (forward, left, right)
- Removed backward direction evaluation (prevents trail collision)
- Simplified tie-breaking: forward > left > right
- Improved space counting with proper 3x3 bot size handling
- Better trail tracking and obstacle avoidance

### Version 2.0.0
- Simplified scoring to focus purely on open space count
- Explicit requirement to evaluate ALL 4 directions every tick
- Removed complex weighted scoring formula

### Version 1.0.0
- Initial specification
- Basic look-ahead strategy with weighted scoring
- Balanced risk profile

---

## Notes

This bot uses a **relative direction strategy** that is both simple and effective:

**Key Design Principles:**
1. **Simplicity:** One clear metric (open space count) drives all decisions
2. **Safety:** Never goes backward (prevents immediate trail collision)
3. **Adaptability:** Relative directions work in any orientation
4. **Performance:** Fast linear scanning with early termination

**Why This Works:**
- More space = more options = better survival chances
- Naturally avoids walls, trails, and other players
- Relative directions prevent self-collision
- Forward preference maintains smooth movement
- Easy to understand, debug, and improve

**Known Limitations:**
- May occasionally collide with own trail in complex scenarios
- Does not predict opponent movements
- Does not detect dead-end traps
- Greedy approach (doesn't plan multiple moves ahead)
- **CRITICAL BUG:** Boundary checking allows array index out of bounds near edges
- **CRITICAL BUG:** Can crash when bot is at x=0, y=0, x=119, or y=119

**Required Fixes:**
1. Change boundary check from `x > 0 && y > 0` to `x >= 1 && y >= 1`
2. Change boundary check from `x < BOARD_SIZE && y < BOARD_SIZE` to `x < BOARD_SIZE - 1 && y < BOARD_SIZE - 1`
3. Add comprehensive edge case testing for all board boundaries
4. Test bot behavior in all four corners
5. Verify offset calculations don't exceed array bounds

**Future Enhancements:**
- Add dead-end detection (look for enclosed spaces)
- Implement opponent movement prediction
- Add adaptive risk tolerance based on game state
- Consider area-based scoring (not just linear paths)