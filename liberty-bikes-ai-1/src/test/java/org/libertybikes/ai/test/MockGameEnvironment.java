package org.libertybikes.ai.test;

import org.libertybikes.ai.AILogic;
import org.libertybikes.ai.AILogic.DIRECTION;
import org.libertybikes.ai.AILogic.GAME_SLOT;
import org.libertybikes.ai.model.GameTick;
import org.libertybikes.ai.model.Obstacle;
import org.libertybikes.ai.model.Player;
import java.util.ArrayList;
import java.util.List;

/**
 * Mock game environment for testing AI logic without running full game server.
 * Simulates game ticks, tracks bot decisions, and analyzes behavior.
 */
public class MockGameEnvironment {
    
    private static final int BOARD_SIZE = 120;
    
    private GAME_SLOT[][] board;
    private AILogic bot;
    private int botX;
    private int botY;
    private DIRECTION botDirection;
    private List<DIRECTION> movementHistory;
    private List<GameTick> tickHistory;
    private int boundaryViolations;
    private int obstacleCollisions;
    private boolean botAlive;
    private int tickCount;
    
    /**
     * Creates a new mock environment
     */
    public MockGameEnvironment() {
        board = new GAME_SLOT[BOARD_SIZE][BOARD_SIZE];
        movementHistory = new ArrayList<>();
        tickHistory = new ArrayList<>();
        botX = 60; // Center
        botY = 60;
        botDirection = DIRECTION.RIGHT;
        boundaryViolations = 0;
        obstacleCollisions = 0;
        botAlive = true;
        tickCount = 0;
        initializeBoard();
    }
    
    /**
     * Initializes the board with all open spaces
     */
    private void initializeBoard() {
        for (int x = 0; x < BOARD_SIZE; x++) {
            for (int y = 0; y < BOARD_SIZE; y++) {
                board[x][y] = GAME_SLOT.OPEN;
            }
        }
    }
    
    /**
     * Sets a custom board configuration
     * @param customBoard Board configuration
     */
    public void setBoard(GAME_SLOT[][] customBoard) {
        this.board = customBoard;
    }
    
    /**
     * Adds a bot to the environment
     * @param logic The AI logic to test
     */
    public void addBot(AILogic logic) {
        this.bot = logic;
    }
    
    /**
     * Sets the bot's starting position
     * @param x X coordinate
     * @param y Y coordinate
     */
    public void setBotPosition(int x, int y) {
        this.botX = x;
        this.botY = y;
    }
    
    /**
     * Adds an obstacle to the board
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     */
    public void addObstacle(int x, int y, int width, int height) {
        for (int dx = 0; dx < width; dx++) {
            for (int dy = 0; dy < height; dy++) {
                if (x + dx < BOARD_SIZE && y + dy < BOARD_SIZE) {
                    board[x + dx][y + dy] = GAME_SLOT.FIXED_OBSTACLE;
                }
            }
        }
    }
    
    /**
     * Runs a specified number of game ticks
     * @param numTicks Number of ticks to simulate
     */
    public void runTicks(int numTicks) {
        for (int i = 0; i < numTicks && botAlive; i++) {
            runSingleTick();
        }
    }
    
    /**
     * Runs a single game tick
     */
    private void runSingleTick() {
        // Store old position to leave trail
        int oldX = botX;
        int oldY = botY;
        
        // Create game tick
        GameTick tick = createGameTick();
        tickHistory.add(tick);
        
        // Get bot decision
        DIRECTION decision = bot.processAiMove(tick);
        movementHistory.add(decision);
        botDirection = decision;
        
        // Update bot position
        updateBotPosition(decision);
        
        // Leave trail at OLD position (but not on first tick - bot starts there)
        if (tickCount > 0 && oldX > 0 && oldX < BOARD_SIZE && oldY > 0 && oldY < BOARD_SIZE) {
            board[oldX][oldY] = GAME_SLOT.PLAYER_TRAIL;
        }
        
        // Increment tick counter
        tickCount++;
        
        // Check for collisions at NEW position
        checkCollisions();
    }
    
    /**
     * Creates a GameTick from current board state
     * @return GameTick object
     */
    private GameTick createGameTick() {
        GameTick tick = new GameTick();
        
        // Create player list
        tick.players = new ArrayList<>();
        Player player = new Player();
        player.id = "test-bot";
        player.x = botX - 1; // Player position is top-left of 3x3
        player.y = botY - 1;
        player.width = 3;
        player.height = 3;
        player.direction = botDirection;
        tick.players.add(player);
        
        // Create obstacle list from board
        tick.obstacles = extractObstacles();
        tick.movingObstacles = new ArrayList<>();
        
        return tick;
    }
    
    /**
     * Extracts obstacles from the board
     * @return List of obstacles
     */
    private List<Obstacle> extractObstacles() {
        List<Obstacle> obstacles = new ArrayList<>();
        boolean[][] visited = new boolean[BOARD_SIZE][BOARD_SIZE];
        
        for (int x = 0; x < BOARD_SIZE; x++) {
            for (int y = 0; y < BOARD_SIZE; y++) {
                if (board[x][y] == GAME_SLOT.FIXED_OBSTACLE && !visited[x][y]) {
                    // Find obstacle bounds
                    int width = 1;
                    int height = 1;
                    
                    // Mark as visited
                    visited[x][y] = true;
                    
                    // Create obstacle
                    Obstacle obs = new Obstacle();
                    obs.x = x;
                    obs.y = y;
                    obs.width = width;
                    obs.height = height;
                    obstacles.add(obs);
                }
            }
        }
        
        return obstacles;
    }
    
    /**
     * Updates bot position based on direction
     * @param direction Direction to move
     */
    private void updateBotPosition(DIRECTION direction) {
        switch (direction) {
            case UP:
                botY--;
                break;
            case DOWN:
                botY++;
                break;
            case LEFT:
                botX--;
                break;
            case RIGHT:
                botX++;
                break;
        }
    }
    
    /**
     * Checks for collisions and boundary violations
     */
    private void checkCollisions() {
        // Check boundaries (bot is 3x3, so center must be at least 2 from edge)
        if (botX < 2 || botX >= BOARD_SIZE - 2 || botY < 2 || botY >= BOARD_SIZE - 2) {
            boundaryViolations++;
            botAlive = false;
            return;
        }
        
        // Check 3x3 area for collisions with obstacles and trails
        // Note: We check for FIXED_OBSTACLE, MOVING_OBSTACLE, and PLAYER_TRAIL
        // We don't check for PLAYER because that's the bot itself
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int checkX = botX + dx;
                int checkY = botY + dy;
                
                if (checkX >= 0 && checkX < BOARD_SIZE && checkY >= 0 && checkY < BOARD_SIZE) {
                    GAME_SLOT slot = board[checkX][checkY];
                    // Collision if we hit an obstacle or trail (but not open space or our own player body)
                    if (slot == GAME_SLOT.FIXED_OBSTACLE ||
                        slot == GAME_SLOT.MOVING_OBSTACLE ||
                        slot == GAME_SLOT.PLAYER_TRAIL) {
                        obstacleCollisions++;
                        botAlive = false;
                        return;
                    }
                }
            }
        }
    }
    
    /**
     * Gets the movement history
     * @return List of directions
     */
    public List<DIRECTION> getMovementHistory() {
        return movementHistory;
    }
    
    /**
     * Gets the tick history
     * @return List of game ticks
     */
    public List<GameTick> getTickHistory() {
        return tickHistory;
    }
    
    /**
     * Gets the number of boundary violations
     * @return Violation count
     */
    public int getBoundaryViolations() {
        return boundaryViolations;
    }
    
    /**
     * Gets the number of obstacle collisions
     * @return Collision count
     */
    public int getObstacleCollisions() {
        return obstacleCollisions;
    }
    
    /**
     * Checks if bot is still alive
     * @return true if alive
     */
    public boolean isBotAlive() {
        return botAlive;
    }
    
    /**
     * Gets the bot's current position
     * @return Array [x, y]
     */
    public int[] getBotPosition() {
        return new int[]{botX, botY};
    }
    
    /**
     * Gets the bot's current direction
     * @return Current direction
     */
    public DIRECTION getBotDirection() {
        return botDirection;
    }
    
    /**
     * Analyzes bot behavior
     * @return Behavior analysis
     */
    public BehaviorAnalysis analyze() {
        return new BehaviorAnalysis(movementHistory, tickHistory);
    }
    
    /**
     * Prints the current board state (for debugging)
     */
    public void printBoard() {
        System.out.println("\n" + "_".repeat(BOARD_SIZE + 2));
        for (int y = 0; y < BOARD_SIZE; y++) {
            System.out.print("|");
            for (int x = 0; x < BOARD_SIZE; x++) {
                char c = ' ';
                if (x == botX && y == botY) {
                    c = 'B'; // Bot
                } else {
                    switch (board[x][y]) {
                        case FIXED_OBSTACLE:
                            c = '#';
                            break;
                        case PLAYER_TRAIL:
                            c = 'x';
                            break;
                        case OPEN:
                            c = ' ';
                            break;
                        default:
                            c = '?';
                    }
                }
                System.out.print(c);
            }
            System.out.println("|");
        }
        System.out.println("_".repeat(BOARD_SIZE + 2));
    }
    
    /**
     * Inner class for behavior analysis
     */
    public static class BehaviorAnalysis {
        private List<DIRECTION> moves;
        private List<GameTick> ticks;
        
        public BehaviorAnalysis(List<DIRECTION> moves, List<GameTick> ticks) {
            this.moves = moves;
            this.ticks = ticks;
        }
        
        public boolean changedDirection() {
            if (moves.size() < 2) return false;
            DIRECTION first = moves.get(0);
            for (DIRECTION d : moves) {
                if (d != first) return true;
            }
            return false;
        }
        
        public boolean hitObstacle() {
            // Would need collision tracking
            return false;
        }
        
        public int getDirectionChanges() {
            int changes = 0;
            for (int i = 1; i < moves.size(); i++) {
                if (moves.get(i) != moves.get(i-1)) {
                    changes++;
                }
            }
            return changes;
        }
    }
}

// Made with Bob
