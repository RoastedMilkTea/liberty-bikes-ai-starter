# Liberty Bikes AI Bot Specification

> **Instructions:** Fill out this specification to describe how you want your bot to behave.
> The AI agent will read this file and generate the corresponding `AILogic.java` implementation.
> Be as specific as possible — the more detail you provide, the better the generated code will be.

---

## Bot Identity

- **Name:** (e.g. PathFinder, WallHugger, Aggressor)
- **Strategy Type:** (choose one: `Defensive`, `Aggressive`, `Balanced`, `Custom`)
- **Version:** 1.0.0
- **Author:** (your name)

---

## Core Behavior

### Decision Making Strategy

**High-Level Approach:**
Describe in plain English how your bot should decide which direction to move each tick.

Example options:
- Look ahead in all directions and pick the one with the most open space
- Always try to move toward the center of the board
- Chase the nearest opponent
- Hug walls to maximize trail area
- Custom: (describe your own approach)

**Critical Rules:**
- The bot CANNOT reverse direction (going backward hits its own trail instantly)
- The bot must respond within 50ms per tick

---

## Look-Ahead Configuration

### Scanning Parameters

- **Look-Ahead Distance:** (e.g. 5 spaces, 10 spaces, unlimited)
- **Directions to Evaluate:** (e.g. forward + left + right, all 4 except reverse)
- **Scan Method:** (e.g. straight-line count, flood fill, weighted scoring)

---

## Obstacle Avoidance

### Obstacle Types to Avoid

- [ ] Fixed obstacles (walls, map boundaries)
- [ ] Moving obstacles
- [ ] Player trails (including own trail)
- [ ] Other players (3x3 bodies)
- [ ] Board boundaries

### Safety Margins

- **Minimum Safe Distance:** (e.g. 0 spaces, 3 spaces)
- **Emergency Threshold:** (what to do when all paths are dangerous)

### Fallback Behavior

**When All Paths Blocked:**
(e.g. continue in current direction, pick the least-bad option)

---

## Risk Assessment

### Risk Tolerance

- **Level:** (choose one: `Low` / `Medium` / `High`)
  - Low = very cautious, avoids anything risky
  - Medium = balanced, will take some risks
  - High = aggressive, willing to take risks for advantage

---

## Advanced Features (Optional)

### Opponent Tracking

- **Enabled:** Yes / No
- If yes, describe how the bot should react to opponents:

### Trap Detection

- **Enabled:** Yes / No
- If yes, describe what counts as a trap and how to escape:

### Special Behaviors

(Describe any other special behaviors here)

---

## Expected Behaviors

### Test Scenarios

**Scenario 1: Open Field**
- **Setup:** Bot in center of empty board
- **Expected:** (describe expected behavior)

**Scenario 2: Near Wall**
- **Setup:** Bot approaching a wall
- **Expected:** (describe expected behavior)

**Scenario 3: Opponent Nearby**
- **Setup:** Another player is close
- **Expected:** (describe expected behavior)

---

## Notes

(Any additional notes, constraints, or ideas for your bot)
