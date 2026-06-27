package org.libertybikes.ai;

import java.util.Arrays;

import org.libertybikes.ai.model.GameTick;
import org.libertybikes.ai.model.Obstacle;
import org.libertybikes.ai.model.Obstacle.MovingObstacle;
import org.libertybikes.ai.model.Player;

/**
 * Liberty Bikes AI Logic - Spec-Driven Implementation
 * 
 * This class contains the AI decision-making logic for your Liberty Bikes bot.
 * The implementation is automatically generated from your bot-spec.md file.
 * 
 * Game Board Information:
 * - Board size: 120x120 grid
 * - Top left corner: [0][0]
 * - Top right corner: [120][0]
 * - Bottom right: [120][120]
 * 
 * Bot Information:
 * - Bot size: 3x3 squares
 * - Game tick rate: 50ms
 * - Must avoid: walls, obstacles, trails, other players
 * 
 * Core Methods:
 * - processAiMove(GameTick): Main decision-making method (GENERATED)
 * - updateBoard(GameTick): Updates internal board state (PRESERVED)
 * - fill(Obstacle): Fills obstacle on board (PRESERVED)
 * - printBoard(): Debug visualization (PRESERVED)
 * 
 * Generated code is injected into processAiMove() and helper methods.
 * Core utility methods are always preserved during code generation.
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

    // ========== CORE FIELDS ==========
    private final GAME_SLOT[][] gameBoard = new GAME_SLOT[BOARD_SIZE][BOARD_SIZE];
    private final String myPlayerId;
    private boolean filledFixedObstacles = false;
    private DIRECTION currentDirection = DIRECTION.RIGHT;
    private int currentX;
    private int currentY;

    /**
     * Constructor - Initializes the AI with the player ID
     * @param myId The unique identifier for this AI player
     */
    public AILogic(String myId) {
        myPlayerId = myId;
        for (int x = 0; x < BOARD_SIZE; x++)
            Arrays.fill(gameBoard[x], GAME_SLOT.OPEN);
    }

    /**
     * Main AI decision-making logic.
     * This method is called every game tick (50ms).
     * 
     * Implementation is generated from bot-spec.md.
     * 
     * @param gameTick Current game state containing all obstacles and players
     * @return Direction to move (UP, DOWN, LEFT, RIGHT)
     */
    public DIRECTION processAiMove(GameTick gameTick) {
        updateBoard(gameTick);
        
        // Find my player
        Player me = null;
        for (Player p : gameTick.players) {
            if (myPlayerId.equals(p.id)) {
                me = p;
                break;
            }
        }
        
        if (me == null || !me.alive) {
            return currentDirection; // Shouldn't happen, but safety first
        }
        
        // Evaluate all four directions
        DIRECTION bestDirection = evaluateBestMove(me, gameTick);
        currentDirection = bestDirection;
        
        return bestDirection;
    }
    
    // ===== GENERATED CODE SECTION START =====
    // Strategy: Defensive (Spec 002)
    // Priorities: survival > open space > escape routes > threat avoidance

    /**
     * Evaluates all possible moves and selects the most defensive (survival-maximizing) option.
     * Implements the defensive strategy from spec 002:
     * - Maximizes reachable open space (flood fill)
     * - Avoids threats: walls, opponents, narrowing corridors
     * - Preserves future escape routes
     * - Avoids confrontation unless it clearly improves survival
     */
    private DIRECTION evaluateBestMove(Player me, GameTick gameTick) {
        DIRECTION[] directions = {DIRECTION.UP, DIRECTION.DOWN, DIRECTION.LEFT, DIRECTION.RIGHT};
        double bestScore = Double.NEGATIVE_INFINITY;
        DIRECTION bestDirection = currentDirection;
        boolean foundValid = false;

        for (DIRECTION dir : directions) {
            // Never reverse
            if (isOpposite(dir, currentDirection)) {
                continue;
            }

            int newX = currentX;
            int newY = currentY;
            switch (dir) {
                case UP:    newY -= 1; break;
                case DOWN:  newY += 1; break;
                case LEFT:  newX -= 1; break;
                case RIGHT: newX += 1; break;
            }

            if (!isValidPosition(newX, newY)) {
                continue;
            }

            double score = scoreDefensiveMove(newX, newY, dir, gameTick);

            if (!foundValid || score > bestScore) {
                bestScore = score;
                bestDirection = dir;
                foundValid = true;
            }
        }

        // Log decision reasoning (FR-007)
        System.out.println("[DefensiveBot] Move=" + bestDirection + " Score=" + String.format("%.1f", bestScore));

        return bestDirection;
    }

    /**
     * Scores a potential move using defensive criteria (FR-001, FR-003):
     * - Space (60%): reachable open cells after this move — primary survival metric
     * - Safety (30%): lookahead corridor depth and exit count
     * - Threat (10%): distance from nearest opponent — farther = safer
     */
    private double scoreDefensiveMove(int newX, int newY, DIRECTION dir, GameTick gameTick) {
        double spaceScore   = calculateSpaceScore(newX, newY);
        double safetyScore  = calculateSafetyScore(newX, newY, dir);
        double threatScore  = calculateThreatDistanceScore(newX, newY, gameTick);

        return (spaceScore * 0.6) + (safetyScore * 0.3) + (threatScore * 0.1);
    }

    /**
     * Space score (0-100): percentage of the board reachable via flood fill from this cell.
     * High space = large survival region = defensive preference (FR-003, SC-006).
     * Uses iterative BFS to avoid stack overflow on large boards (FR-006).
     */
    private double calculateSpaceScore(int startX, int startY) {
        int reachable = floodFillBFS(startX, startY);
        // Normalize against total board cells; cap at 100
        return Math.min((reachable * 100.0) / (BOARD_SIZE * BOARD_SIZE), 100.0);
    }

    /**
     * Iterative BFS flood fill — counts open cells reachable from (startX, startY).
     * Uses a queue implemented as a pre-allocated int array to stay fast (FR-006).
     */
    private int floodFillBFS(int startX, int startY) {
        boolean[][] visited = new boolean[BOARD_SIZE][BOARD_SIZE];
        // Queue encoded as interleaved x,y pairs
        int[] queue = new int[BOARD_SIZE * BOARD_SIZE * 2];
        int head = 0, tail = 0;
        int count = 0;

        visited[startX][startY] = true;
        queue[tail++] = startX;
        queue[tail++] = startY;

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (head < tail) {
            int cx = queue[head++];
            int cy = queue[head++];
            count++;

            for (int i = 0; i < 4; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];
                if (nx >= 0 && nx < BOARD_SIZE && ny >= 0 && ny < BOARD_SIZE
                        && !visited[nx][ny] && gameBoard[nx][ny] == GAME_SLOT.OPEN) {
                    visited[nx][ny] = true;
                    queue[tail++] = nx;
                    queue[tail++] = ny;
                }
            }
        }

        return count;
    }

    /**
     * Safety score (0-100): evaluates corridor depth and exit availability (FR-002, FR-004).
     * Looks ahead 15 cells in the chosen direction and counts available exits.
     * Fewer exits or shorter safe corridor = lower score.
     */
    private double calculateSafetyScore(int x, int y, DIRECTION dir) {
        // Lookahead: check up to 15 steps in this direction (FR-002: minimum 3, balanced: 12-15)
        int lookaheadDepth = 15;
        int safeSteps = 0;
        int cx = x, cy = y;

        for (int i = 0; i < lookaheadDepth; i++) {
            switch (dir) {
                case UP:    cy -= 1; break;
                case DOWN:  cy += 1; break;
                case LEFT:  cx -= 1; break;
                case RIGHT: cx += 1; break;
            }
            if (!isValidPosition(cx, cy)) break;
            safeSteps++;
        }

        double corridorScore = (safeSteps * 100.0) / lookaheadDepth;

        // Exit count from the candidate cell — fewer exits = danger (FR-004)
        int exits = countAvailableExits(x, y);
        double exitScore = exits * 25.0; // 4 exits -> 100, 0 exits -> 0

        // Penalize heavily if reachable space is tiny (trap detection — FR-008, SC-006)
        int reachable = floodFillBFS(x, y);
        double trapPenalty = (reachable < 10) ? -50.0 : 0.0;

        return Math.max(0, (corridorScore * 0.5) + (exitScore * 0.5) + trapPenalty);
    }

    /**
     * Threat distance score (0-100): farther from all opponents = higher score (FR-004, FR-009).
     * Encourages conflict avoidance and escape from local pressure (FR-010, User Story 2).
     */
    private double calculateThreatDistanceScore(int x, int y, GameTick gameTick) {
        double minDist = Double.MAX_VALUE;

        for (Player p : gameTick.players) {
            if (!p.id.equals(myPlayerId) && p.alive) {
                int ox = p.x + 1; // Center of opponent's 3x3
                int oy = p.y + 1;
                double dist = manhattanDistance(x, y, ox, oy);
                minDist = Math.min(minDist, dist);
            }
        }

        if (minDist == Double.MAX_VALUE) {
            return 100.0; // No opponents — perfectly safe
        }

        // Clamp to 0-100: distance of 50+ cells = maximum safety
        return Math.min(minDist * 2.0, 100.0);
    }

    /**
     * Counts available exits from a position (how many adjacent cells are open).
     * Used for trap detection and safety scoring (FR-004).
     */
    private int countAvailableExits(int x, int y) {
        int exits = 0;
        int[][] deltas = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] d : deltas) {
            if (isValidPosition(x + d[0], y + d[1])) exits++;
        }
        return exits;
    }

    // ===== GENERATED CODE SECTION END =====
    
    /**
     * Checks if a position is valid (within bounds and not blocked)
     */
    private boolean isValidPosition(int x, int y) {
        if (x < 0 || x >= BOARD_SIZE || y < 0 || y >= BOARD_SIZE) {
            return false;
        }
        return gameBoard[x][y] == GAME_SLOT.OPEN;
    }
    
    /**
     * Calculates Manhattan distance between two points
     */
    private double manhattanDistance(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }
    
    /**
     * Checks if two directions are opposite
     */
    private boolean isOpposite(DIRECTION dir1, DIRECTION dir2) {
        return (dir1 == DIRECTION.UP && dir2 == DIRECTION.DOWN) ||
               (dir1 == DIRECTION.DOWN && dir2 == DIRECTION.UP) ||
               (dir1 == DIRECTION.LEFT && dir2 == DIRECTION.RIGHT) ||
               (dir1 == DIRECTION.RIGHT && dir2 == DIRECTION.LEFT);
    }

    // ========== CORE UTILITY METHODS (ALWAYS PRESERVED) ==========
    
    /**
     * Updates the internal game board representation with the current game state.
     * This method:
     * 1. Fills fixed obstacles (only once)
     * 2. Erases and redraws moving obstacles
     * 3. Erases and redraws players
     * 4. Updates the AI's current position
     * 
     * @param currentBoard The current game state
     */
    private void updateBoard(GameTick currentBoard) {
        // Only fill static obstacles once
        if (!filledFixedObstacles) {
            for (Obstacle o : currentBoard.obstacles)
                fill(o);
            filledFixedObstacles = true;
        }

        // Erase moving obstacles and players each turn so they can be re-drawn
        for (int x = 0; x < BOARD_SIZE; x++)
            for (int y = 0; y < BOARD_SIZE; y++)
                if (gameBoard[x][y] == GAME_SLOT.MOVING_OBSTACLE || gameBoard[x][y] == GAME_SLOT.PLAYER)
                    gameBoard[x][y] = GAME_SLOT.OPEN;

        // Re-draw moving obstacles
        for (MovingObstacle o : currentBoard.movingObstacles)
            fill(o);

        // Re-draw players
        for (Player p : currentBoard.players) {
            fill(p);
            if (myPlayerId.equals(p.id)) {
                // Update my location
                currentX = p.x + 1;
                currentY = p.y + 1;
            }
        }
    }

    /**
     * Fills the {@code gameBoard} 2d array with the corresponding spaces occupied
     * by the supplied Obstacle
     * 
     * @param o The obstacle to fill on the game board
     */
    private void fill(Obstacle o) {
        GAME_SLOT type = GAME_SLOT.FIXED_OBSTACLE;
        if (o instanceof Player)
            type = GAME_SLOT.PLAYER;
        else if (o instanceof MovingObstacle)
            type = GAME_SLOT.MOVING_OBSTACLE;
        for (int w = 0; w < o.width; w++) {
            for (int h = 0; h < o.height; h++) {
                // Render the center slot of a 3x3 player as its trail
                if (type == GAME_SLOT.PLAYER && w == 1 && h == 1)
                    gameBoard[o.x + w][o.y + h] = GAME_SLOT.PLAYER_TRAIL;
                else if (type == GAME_SLOT.PLAYER && gameBoard[o.x + w][o.y + h] == GAME_SLOT.PLAYER_TRAIL)
                    ; // do nothing (don't overwrite player trails with player slots)
                else
                    gameBoard[o.x + w][o.y + h] = type;
            }
        }
    }

    /**
     * Prints a textual representation of {@code gameBoard} 2d array to System.out
     * '#' = fixed obstacle
     * '*' = moving obstacle
     * 'X' = player
     * 'x' = player's trail
     * ' ' = open space
     * 
     * Note: Prints 120 lines of output. Use for debugging only.
     */
    private void printBoard() {
        StringBuilder sb = new StringBuilder(BOARD_SIZE * BOARD_SIZE + BOARD_SIZE + 1);
        sb.append('\n');
        for (int b = 0; b < BOARD_SIZE + 2; b++)
            sb.append('_');
        sb.append('\n');
        for (int y = 0; y < BOARD_SIZE; y++) {
            sb.append('|');
            for (int x = 0; x < BOARD_SIZE; x++) {
                char c = ' ';
                GAME_SLOT slot = gameBoard[x][y];
                switch (slot) {
                    case FIXED_OBSTACLE:
                        c = '#';
                        break;
                    case MOVING_OBSTACLE:
                        c = '*';
                        break;
                    case PLAYER:
                        c = 'X';
                        break;
                    case PLAYER_TRAIL:
                        c = 'x';
                        break;
                    case OPEN:
                        break; // leave blank
                    default:
                        throw new IllegalArgumentException("Unknown slot type: " + slot);
                }
                sb.append(c);
            }
            sb.append("|\n");
        }
        for (int b = 0; b < BOARD_SIZE + 2; b++)
            sb.append('_');
        System.out.println(sb.toString());
    }
    
    /**
     * Gets the current X position of the bot (center of 3x3)
     * @return Current X coordinate
     */
    protected int getCurrentX() {
        return currentX;
    }
    
    /**
     * Gets the current Y position of the bot (center of 3x3)
     * @return Current Y coordinate
     */
    protected int getCurrentY() {
        return currentY;
    }
    
    /**
     * Gets the current direction of the bot
     * @return Current direction
     */
    protected DIRECTION getCurrentDirection() {
        return currentDirection;
    }
    
    /**
     * Gets the game board state
     * @return 2D array representing the game board
     */
    protected GAME_SLOT[][] getGameBoard() {
        return gameBoard;
    }
    
    /**
     * Gets the board size constant
     * @return Board size (120)
     */
    protected int getBoardSize() {
        return BOARD_SIZE;
    }
}

// Made with Bob
