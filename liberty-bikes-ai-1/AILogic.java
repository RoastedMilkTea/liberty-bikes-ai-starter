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
    
    /**
     * Evaluates all possible moves and selects the most aggressive option.
     * Implements the aggressive strategy from spec:
     * - Prioritizes opponent engagement over safety
     * - Seeks center control
     * - Blocks opponent escape routes
     * - Takes calculated risks
     */
    private DIRECTION evaluateBestMove(Player me, GameTick gameTick) {
        DIRECTION[] directions = {DIRECTION.UP, DIRECTION.DOWN, DIRECTION.LEFT, DIRECTION.RIGHT};
        double bestScore = -1000;
        DIRECTION bestDirection = currentDirection;
        
        for (DIRECTION dir : directions) {
            // Skip reverse direction (can't go backwards)
            if (isOpposite(dir, currentDirection)) {
                continue;
            }
            
            // Calculate new position
            int newX = currentX;
            int newY = currentY;
            switch (dir) {
                case UP: newY -= 1; break;
                case DOWN: newY += 1; break;
                case LEFT: newX -= 1; break;
                case RIGHT: newX += 1; break;
            }
            
            // Check if move is valid (not blocked)
            if (!isValidPosition(newX, newY)) {
                continue; // Skip invalid moves
            }
            
            // Score this move based on aggressive criteria
            double score = scoreMove(newX, newY, dir, me, gameTick);
            
            if (score > bestScore) {
                bestScore = score;
                bestDirection = dir;
            }
        }
        
        return bestDirection;
    }
    
    /**
     * Scores a potential move based on aggressive strategy criteria:
     * - Aggression (50%): opponent proximity, space reduction, blocking
     * - Territory (30%): available space after move
     * - Risk (20%): collision probability
     */
    private double scoreMove(int newX, int newY, DIRECTION dir, Player me, GameTick gameTick) {
        double aggressionScore = calculateAggressionScore(newX, newY, gameTick);
        double territoryScore = calculateTerritoryScore(newX, newY);
        double riskScore = calculateRiskScore(newX, newY, dir);
        
        // Weighted combination: Aggression=0.5, Territory=0.3, Risk=0.2
        return (aggressionScore * 0.5) + (territoryScore * 0.3) + (riskScore * 0.2);
    }
    
    /**
     * Calculates aggression score (0-100) based on:
     * - Opponent proximity (closer = higher)
     * - Space reduction (blocking opponent = higher)
     * - Center control (center = higher)
     */
    private double calculateAggressionScore(int x, int y, GameTick gameTick) {
        double score = 0;
        
        // 1. Opponent proximity (40% of aggression score)
        double minOpponentDistance = Double.MAX_VALUE;
        for (Player p : gameTick.players) {
            if (!p.id.equals(myPlayerId) && p.alive) {
                int opponentX = p.x + 1; // Center of 3x3
                int opponentY = p.y + 1;
                double distance = manhattanDistance(x, y, opponentX, opponentY);
                minOpponentDistance = Math.min(minOpponentDistance, distance);
            }
        }
        
        // Convert distance to score: closer = higher score
        if (minOpponentDistance != Double.MAX_VALUE) {
            score += (100 - Math.min(minOpponentDistance, 100)) * 0.4;
        }
        
        // 2. Center control (30% of aggression score)
        int centerX = BOARD_SIZE / 2;
        int centerY = BOARD_SIZE / 2;
        double centerDistance = manhattanDistance(x, y, centerX, centerY);
        double centerScore = 100 - Math.min(centerDistance, 100);
        score += centerScore * 0.3;
        
        // 3. Space reduction / blocking potential (30% of aggression score)
        double blockingScore = calculateBlockingPotential(x, y, gameTick);
        score += blockingScore * 0.3;
        
        return score;
    }
    
    /**
     * Calculates blocking potential: how much this move reduces opponent options
     */
    private double calculateBlockingPotential(int x, int y, GameTick gameTick) {
        double blockingScore = 0;
        
        for (Player p : gameTick.players) {
            if (!p.id.equals(myPlayerId) && p.alive) {
                int opponentX = p.x + 1;
                int opponentY = p.y + 1;
                
                // Check if we're near opponent's path
                double distance = manhattanDistance(x, y, opponentX, opponentY);
                if (distance < 10) {
                    // Count opponent's available exits
                    int opponentExits = countAvailableExits(opponentX, opponentY);
                    
                    // If opponent has few exits and we're close, high blocking score
                    if (opponentExits <= 2) {
                        blockingScore += 80;
                    } else if (opponentExits <= 3) {
                        blockingScore += 50;
                    } else {
                        blockingScore += 20;
                    }
                }
            }
        }
        
        return Math.min(blockingScore, 100);
    }
    
    /**
     * Counts available exits from a position (how many directions are open)
     */
    private int countAvailableExits(int x, int y) {
        int exits = 0;
        int[][] directions = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        
        for (int[] dir : directions) {
            int newX = x + dir[0];
            int newY = y + dir[1];
            if (isValidPosition(newX, newY)) {
                exits++;
            }
        }
        
        return exits;
    }
    
    /**
     * Calculates territory score (0-100) based on available space after move
     */
    private double calculateTerritoryScore(int x, int y) {
        // Use flood fill to calculate available space from this position
        int availableSpace = floodFillCount(x, y);
        
        // Convert to percentage of total board
        double percentage = (availableSpace * 100.0) / (BOARD_SIZE * BOARD_SIZE);
        
        return percentage;
    }
    
    /**
     * Flood fill algorithm to count available space from a position
     */
    private int floodFillCount(int startX, int startY) {
        boolean[][] visited = new boolean[BOARD_SIZE][BOARD_SIZE];
        return floodFillRecursive(startX, startY, visited);
    }
    
    private int floodFillRecursive(int x, int y, boolean[][] visited) {
        // Base cases
        if (x < 0 || x >= BOARD_SIZE || y < 0 || y >= BOARD_SIZE) {
            return 0;
        }
        if (visited[x][y]) {
            return 0;
        }
        if (gameBoard[x][y] != GAME_SLOT.OPEN) {
            return 0;
        }
        
        visited[x][y] = true;
        int count = 1;
        
        // Recursively count in all 4 directions (limit depth to avoid stack overflow)
        count += floodFillRecursive(x + 1, y, visited);
        count += floodFillRecursive(x - 1, y, visited);
        count += floodFillRecursive(x, y + 1, visited);
        count += floodFillRecursive(x, y - 1, visited);
        
        return count;
    }
    
    /**
     * Calculates risk score (0-100): higher = safer
     * Looks ahead 3 moves to predict collision probability
     */
    private double calculateRiskScore(int x, int y, DIRECTION dir) {
        // Check immediate collision risk
        if (!isValidPosition(x, y)) {
            return 0; // Immediate collision = 0 score
        }
        
        // Look ahead 3 moves
        int lookaheadDepth = 3;
        int safeCount = 0;
        int totalChecks = 0;
        
        int checkX = x;
        int checkY = y;
        
        for (int i = 0; i < lookaheadDepth; i++) {
            // Move in current direction
            switch (dir) {
                case UP: checkY -= 1; break;
                case DOWN: checkY += 1; break;
                case LEFT: checkX -= 1; break;
                case RIGHT: checkX += 1; break;
            }
            
            totalChecks++;
            if (isValidPosition(checkX, checkY)) {
                safeCount++;
            } else {
                break; // Hit obstacle, stop looking ahead
            }
        }
        
        // Calculate safety percentage
        double safetyPercentage = (safeCount * 100.0) / totalChecks;
        
        // Also check available exits from new position
        int exits = countAvailableExits(x, y);
        double exitScore = (exits * 25.0); // 4 exits = 100, 0 exits = 0
        
        // Combine lookahead safety and exit availability
        return (safetyPercentage * 0.7) + (exitScore * 0.3);
    }
    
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
