# Liberty Bikes — Game Constitution

**Scope**: These facts are true for every bot in every game, regardless of strategy.
Copy this document into any new bot spec folder. Do not modify it for individual strategies.

---

## The Game

Liberty Bikes is a real-time multiplayer arena game.
Each player controls a bike that moves continuously across a 2D grid, leaving a permanent trail behind it.
The goal is to be the **last bike alive**.

A player is eliminated the instant their bike moves into any occupied cell:
- Their own trail
- Another player's trail
- Another player's body (3×3 block)
- A fixed obstacle
- A moving obstacle
- The board boundary

There is no scoring, no points, and no partial credit. **Survival is the only objective.**

---

## Board

| Property | Value |
|----------|-------|
| Grid size | 120 × 120 cells |
| Top-left corner | `[0][0]` |
| Bottom-right corner | `[119][119]` |
| Coordinate system | `x` = column (left→right), `y` = row (top→bottom) |
| Cell states | `OPEN`, `FIXED_OBSTACLE`, `MOVING_OBSTACLE`, `PLAYER`, `PLAYER_TRAIL` |

Boundaries are hard walls. Stepping outside `[0..119]` in either axis is instant elimination.

---

## Players (Bots)

| Property | Value |
|----------|-------|
| Body size | 3×3 cells (the `x, y` reported is the **top-left** corner) |
| Center position | `x + 1`, `y + 1` |
| Trail | Left at the center cell `(x+1, y+1)` every tick; persists for the entire game |
| Directions | `UP`, `DOWN`, `LEFT`, `RIGHT` — exactly one per tick |
| Reverse | Illegal — going backward immediately hits own trail |
| Alive flag | `player.alive` — always check before reading position |

Player trails are **not** included in the game tick message.
Your bot must track them itself by recording center positions each turn (handled by `updateBoard()` in `AILogic.java`).

---

## Obstacles

| Type | Behaviour |
|------|-----------|
| `FIXED_OBSTACLE` | Permanent, written to `gameBoard` once on first tick |
| `MOVING_OBSTACLE` | Redrawn each tick; can erase player trails it passes over |

---

## Game Tick

The game engine sends a JSON message every **50 ms** with this shape:

```json
{
  "movingObstacles": [ { "x": int, "y": int, "width": int, "height": int }, ... ],
  "obstacles":       [ { "x": int, "y": int, "width": int, "height": int }, ... ],
  "players": [
    {
      "id": "string",
      "name": "string",
      "color": "#rrggbb",
      "status": "string",
      "alive": true|false,
      "x": int,
      "y": int,
      "width": 3,
      "height": 3,
      "direction": "UP"|"DOWN"|"LEFT"|"RIGHT"
    },
    ...
  ]
}
```

Your bot **must return a direction within 50 ms** or the engine falls back to the last submitted direction.

---

## Hard Constraints (apply to every bot)

| # | Constraint |
|---|-----------|
| C-1 | Decision time ≤ 50 ms per tick (hard engine limit) |
| C-2 | Never return the reverse of the current direction |
| C-3 | Always validate bounds before accessing `gameBoard[x][y]`: `0 ≤ x,y ≤ 119` |
| C-4 | Always null-check / alive-check players before reading their position |
| C-5 | Must handle the case where all three non-reverse directions are blocked (return current direction as last resort) |
| C-6 | `gameBoard` is `[x][y]` — column first, row second |

---

## Win Condition

Last player with `alive == true` wins. Every other outcome is defeat.
A defensive bot that outlasts an aggressive bot wins even if it never directly threatens anyone.

---

## What Your Bot Controls

Your bot controls **only** the return value of `processAiMove(GameTick)`:
one of `DIRECTION.UP`, `DIRECTION.DOWN`, `DIRECTION.LEFT`, `DIRECTION.RIGHT`.

Everything else — movement, trail drawing, collision detection, elimination — is handled by the game engine.
