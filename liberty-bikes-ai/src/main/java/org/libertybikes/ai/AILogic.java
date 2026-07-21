package org.libertybikes.ai;

import java.util.Arrays;

import org.libertybikes.ai.model.GameTick;
import org.libertybikes.ai.model.Obstacle;
import org.libertybikes.ai.model.Obstacle.MovingObstacle;
import org.libertybikes.ai.model.Player;

/**
 * Represents the main logic of your custom Liberty Bikes AI. Every game tick,
 * AIWebSocket will call processAiMove(GameTick) where the argument represents
 * the current state of the game board. Use this information to decide when to
 * change your bike's direction.
 *
 * Game Board:
 * - 2D grid of size 120x120
 * - Top-left corner is [0][0], bottom-right is [119][119]
 *
 * Obstacles (including players):
 * - Each obstacle is a rectangle; its (x, y) is the top-left of the rectangle
 * - Width and height tell you the full space it occupies
 *
 * Player trails:
 * - Each tick a player leaves a trail at the center of their 3x3 body
 * - Trails are NOT included in the game tick message; you must track them yourself
 * - Moving obstacles can erase player trails
 */
public class AILogic {

    private static final int BOARD_SIZE = 120;

    public static enum DIRECTION {
        UP, DOWN, LEFT, RIGHT
    };

    public static enum GAME_SLOT {
        OPEN,
        FIXED_OBSTACLE,
        MOVING_OBSTACLE,
        PLAYER,
        PLAYER_TRAIL
    }

    private final GAME_SLOT[][] gameBoard = new GAME_SLOT[BOARD_SIZE][BOARD_SIZE];
    private final String myPlayerId;
    private boolean filledFixedObstacles = false;
    private DIRECTION currentDirection = DIRECTION.RIGHT;
    private int currentX;
    private int currentY;

    public AILogic(String myId) {
        myPlayerId = myId;
        for (int x = 0; x < BOARD_SIZE; x++)
            Arrays.fill(gameBoard[x], GAME_SLOT.OPEN);
    }

    /**
     * Main AI decision method — called every game tick (~50ms).
     *
     * The game board is updated for you before this method returns.
     * Use {@code currentX}, {@code currentY}, and {@code currentDirection}
     * to know where you are and where you're heading.
     * Use {@code gameBoard[x][y]} to check what occupies any position.
     *
     * @param gameTick Current game state (players, obstacles, moving obstacles)
     * @return The direction your bike should move this tick
     */
    public DIRECTION processAiMove(GameTick gameTick) {
        updateBoard(gameTick);

        // TODO: Implement your AI strategy here.
        // Replace the line below with your own logic.
        return currentDirection;
    }

    // -------------------------------------------------------------------------
    // Core utility methods — do not modify these
    // -------------------------------------------------------------------------

    private void updateBoard(GameTick currentBoard) {
        if (!filledFixedObstacles) {
            for (Obstacle o : currentBoard.obstacles)
                fill(o);
            filledFixedObstacles = true;
        }

        for (int x = 0; x < BOARD_SIZE; x++)
            for (int y = 0; y < BOARD_SIZE; y++)
                if (gameBoard[x][y] == GAME_SLOT.MOVING_OBSTACLE || gameBoard[x][y] == GAME_SLOT.PLAYER)
                    gameBoard[x][y] = GAME_SLOT.OPEN;

        for (MovingObstacle o : currentBoard.movingObstacles)
            fill(o);

        for (Player p : currentBoard.players) {
            fill(p);
            if (myPlayerId.equals(p.id)) {
                currentX = p.x + 1;
                currentY = p.y + 1;
            }
        }
    }

    private void fill(Obstacle o) {
        GAME_SLOT type = GAME_SLOT.FIXED_OBSTACLE;
        if (o instanceof Player)
            type = GAME_SLOT.PLAYER;
        else if (o instanceof MovingObstacle)
            type = GAME_SLOT.MOVING_OBSTACLE;
        for (int w = 0; w < o.width; w++) {
            for (int h = 0; h < o.height; h++) {
                if (type == GAME_SLOT.PLAYER && w == 1 && h == 1)
                    gameBoard[o.x + w][o.y + h] = GAME_SLOT.PLAYER_TRAIL;
                else if (type == GAME_SLOT.PLAYER && gameBoard[o.x + w][o.y + h] == GAME_SLOT.PLAYER_TRAIL)
                    ; // preserve existing trail under the player body
                else
                    gameBoard[o.x + w][o.y + h] = type;
            }
        }
    }
}
