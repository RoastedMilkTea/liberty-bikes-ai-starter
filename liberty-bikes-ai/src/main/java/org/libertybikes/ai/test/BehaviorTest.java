package org.libertybikes.ai.test;

import org.libertybikes.ai.AILogic;
import org.libertybikes.ai.AILogic.DIRECTION;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests bot behavior patterns to detect problematic implementations.
 * Detects: straight-line bots, stuck bots, boundary violations, etc.
 */
public class BehaviorTest {
    
    private static final int TEST_TICKS = 100;
    private static final double STRAIGHT_LINE_THRESHOLD = 0.95;
    private static final double STUCK_THRESHOLD = 0.30;
    
    /**
     * Runs all behavioral tests on an AILogic instance
     * @param logic The AI logic to test
     * @param environment Mock environment with movement history
     * @return Test results
     */
    public TestResult run(AILogic logic, MockGameEnvironment environment) {
        TestResult result = new TestResult("Behavioral Tests");
        long startTime = System.currentTimeMillis();
        
        List<DIRECTION> moves = environment.getMovementHistory();
        
        // Test 1: Straight-line detection
        result.addTestCase(testStraightLine(moves));
        
        // Test 2: Stuck pattern detection
        result.addTestCase(testStuckPattern(moves));
        
        // Test 3: Direction variety
        result.addTestCase(testDirectionVariety(moves));
        
        // Test 4: Boundary awareness
        result.addTestCase(testBoundaryAwareness(environment));
        
        // Test 5: Obstacle avoidance
        result.addTestCase(testObstacleAvoidance(environment));
        
        result.setExecutionTime(System.currentTimeMillis() - startTime);
        return result;
    }
    
    /**
     * Tests if bot goes in a straight line too often
     * @param moves List of direction moves
     * @return Test case result
     */
    private TestCase testStraightLine(List<DIRECTION> moves) {
        if (moves.size() < 20) {
            return new TestCase("Straight-Line Detection", true, 
                "Insufficient data (need at least 20 moves)");
        }
        
        // Count occurrences of each direction
        Map<DIRECTION, Integer> counts = new HashMap<>();
        for (DIRECTION d : moves) {
            counts.merge(d, 1, Integer::sum);
        }
        
        // Find max percentage
        int maxCount = counts.values().stream().max(Integer::compare).orElse(0);
        double percentage = maxCount / (double) moves.size();
        
        boolean passed = percentage < STRAIGHT_LINE_THRESHOLD;
        
        String message;
        if (passed) {
            message = String.format("Direction variety confirmed (max: %.1f%%)", percentage * 100);
        } else {
            DIRECTION dominantDir = null;
            for (Map.Entry<DIRECTION, Integer> entry : counts.entrySet()) {
                if (entry.getValue() == maxCount) {
                    dominantDir = entry.getKey();
                    break;
                }
            }
            message = String.format("FAIL: Bot goes %s %.1f%% of the time (threshold: %.1f%%)", 
                dominantDir, percentage * 100, STRAIGHT_LINE_THRESHOLD * 100);
        }
        
        String details = String.format("Direction counts: UP=%d, DOWN=%d, LEFT=%d, RIGHT=%d",
            counts.getOrDefault(DIRECTION.UP, 0),
            counts.getOrDefault(DIRECTION.DOWN, 0),
            counts.getOrDefault(DIRECTION.LEFT, 0),
            counts.getOrDefault(DIRECTION.RIGHT, 0));
        
        return new TestCase("Straight-Line Detection", passed, message, details);
    }
    
    /**
     * Tests if bot gets stuck in oscillating patterns
     * @param moves List of direction moves
     * @return Test case result
     */
    private TestCase testStuckPattern(List<DIRECTION> moves) {
        if (moves.size() < 10) {
            return new TestCase("Stuck Pattern Detection", true, 
                "Insufficient data");
        }
        
        // Count oscillations (opposite directions within 2 moves)
        int oscillations = 0;
        for (int i = 2; i < moves.size(); i++) {
            if (isOpposite(moves.get(i), moves.get(i-2))) {
                oscillations++;
            }
        }
        
        double oscillationRate = oscillations / (double) moves.size();
        boolean passed = oscillationRate < STUCK_THRESHOLD;
        
        String message;
        if (passed) {
            message = String.format("No stuck pattern (oscillation: %.1f%%)", oscillationRate * 100);
        } else {
            message = String.format("FAIL: High oscillation rate: %.1f%% (threshold: %.1f%%)",
                oscillationRate * 100, STUCK_THRESHOLD * 100);
        }
        
        String details = String.format("Detected %d oscillations in %d moves", oscillations, moves.size());
        
        return new TestCase("Stuck Pattern Detection", passed, message, details);
    }
    
    /**
     * Tests if bot uses multiple directions
     * @param moves List of direction moves
     * @return Test case result
     */
    private TestCase testDirectionVariety(List<DIRECTION> moves) {
        if (moves.isEmpty()) {
            return new TestCase("Direction Variety", false, "No moves recorded");
        }
        
        // Count unique directions used
        Map<DIRECTION, Integer> counts = new HashMap<>();
        for (DIRECTION d : moves) {
            counts.put(d, 1);
        }
        
        int uniqueDirections = counts.size();
        boolean passed = uniqueDirections >= 2;
        
        String message;
        if (passed) {
            message = String.format("Uses %d/4 directions", uniqueDirections);
        } else {
            message = String.format("FAIL: Only uses %d direction(s)", uniqueDirections);
        }
        
        String details = "Directions used: " + String.join(", ", 
            counts.keySet().stream().map(Object::toString).toArray(String[]::new));
        
        return new TestCase("Direction Variety", passed, message, details);
    }
    
    /**
     * Tests if bot respects board boundaries
     * @param environment Mock environment
     * @return Test case result
     */
    private TestCase testBoundaryAwareness(MockGameEnvironment environment) {
        int violations = environment.getBoundaryViolations();
        boolean passed = violations == 0;
        
        String message;
        if (passed) {
            message = "No boundary violations detected";
        } else {
            message = String.format("FAIL: %d boundary violation(s)", violations);
        }
        
        return new TestCase("Boundary Awareness", passed, message);
    }
    
    /**
     * Tests if bot avoids obstacles
     * @param environment Mock environment
     * @return Test case result
     */
    private TestCase testObstacleAvoidance(MockGameEnvironment environment) {
        int collisions = environment.getObstacleCollisions();
        boolean passed = collisions == 0;
        
        String message;
        if (passed) {
            message = "No obstacle collisions detected";
        } else {
            message = String.format("FAIL: %d obstacle collision(s)", collisions);
        }
        
        return new TestCase("Obstacle Avoidance", passed, message);
    }
    
    /**
     * Checks if two directions are opposite
     * @param d1 First direction
     * @param d2 Second direction
     * @return true if opposite
     */
    private boolean isOpposite(DIRECTION d1, DIRECTION d2) {
        return (d1 == DIRECTION.UP && d2 == DIRECTION.DOWN) ||
               (d1 == DIRECTION.DOWN && d2 == DIRECTION.UP) ||
               (d1 == DIRECTION.LEFT && d2 == DIRECTION.RIGHT) ||
               (d1 == DIRECTION.RIGHT && d2 == DIRECTION.LEFT);
    }
    
    /**
     * Analyzes decision quality over time
     * @param moves List of moves
     * @return Quality score (0.0 to 1.0)
     */
    public double analyzeDecisionQuality(List<DIRECTION> moves) {
        if (moves.size() < 10) return 0.5;
        
        // Calculate variety score
        Map<DIRECTION, Integer> counts = new HashMap<>();
        for (DIRECTION d : moves) {
            counts.merge(d, 1, Integer::sum);
        }
        
        double varietyScore = counts.size() / 4.0;
        
        // Calculate consistency score (not too oscillating)
        int oscillations = 0;
        for (int i = 2; i < moves.size(); i++) {
            if (isOpposite(moves.get(i), moves.get(i-2))) {
                oscillations++;
            }
        }
        double consistencyScore = 1.0 - (oscillations / (double) moves.size());
        
        // Combined score
        return (varietyScore * 0.6) + (consistencyScore * 0.4);
    }
}

// Made with Bob
