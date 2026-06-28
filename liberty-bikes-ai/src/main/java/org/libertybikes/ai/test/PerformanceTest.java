package org.libertybikes.ai.test;

import org.libertybikes.ai.AILogic;
import org.libertybikes.ai.model.GameTick;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests AI performance characteristics.
 * Ensures execution time is within acceptable limits.
 */
public class PerformanceTest {
    
    private static final long MAX_EXECUTION_TIME_MS = 50;
    private static final int PERFORMANCE_TEST_ITERATIONS = 100;
    
    /**
     * Runs performance tests
     * @param logic The AI logic to test
     * @param environment Mock environment
     * @return Test results
     */
    public TestResult run(AILogic logic, MockGameEnvironment environment) {
        TestResult result = new TestResult("Performance Tests");
        long startTime = System.currentTimeMillis();
        
        // Test 1: Execution time
        result.addTestCase(testExecutionTime(logic, environment));
        
        // Test 2: Memory usage (basic check)
        result.addTestCase(testMemoryUsage());
        
        // Test 3: No exceptions
        result.addTestCase(testStability(logic, environment));
        
        result.setExecutionTime(System.currentTimeMillis() - startTime);
        return result;
    }
    
    /**
     * Tests that AI executes within time limit
     * @param logic The AI logic
     * @param environment Mock environment
     * @return Test case result
     */
    private TestCase testExecutionTime(AILogic logic, MockGameEnvironment environment) {
        List<Long> executionTimes = new ArrayList<>();
        List<GameTick> ticks = environment.getTickHistory();
        
        if (ticks.isEmpty()) {
            return new TestCase("Execution Time", true, 
                "No ticks to measure");
        }
        
        // Measure execution time for each tick
        for (GameTick tick : ticks) {
            long start = System.nanoTime();
            logic.processAiMove(tick);
            long end = System.nanoTime();
            executionTimes.add((end - start) / 1_000_000); // Convert to ms
        }
        
        // Calculate statistics
        long maxTime = executionTimes.stream().max(Long::compare).orElse(0L);
        double avgTime = executionTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        
        boolean passed = maxTime <= MAX_EXECUTION_TIME_MS;
        
        String message;
        if (passed) {
            message = String.format("Average: %.2fms, Max: %dms (limit: %dms)", 
                avgTime, maxTime, MAX_EXECUTION_TIME_MS);
        } else {
            message = String.format("FAIL: Max execution time %dms exceeds limit of %dms",
                maxTime, MAX_EXECUTION_TIME_MS);
        }
        
        String details = String.format("Tested %d ticks. Avg: %.2fms, Max: %dms, Min: %dms",
            executionTimes.size(), avgTime, maxTime,
            executionTimes.stream().min(Long::compare).orElse(0L));
        
        return new TestCase("Execution Time", passed, message, details);
    }
    
    /**
     * Tests memory usage (basic check)
     * @return Test case result
     */
    private TestCase testMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        long maxMemory = runtime.maxMemory();
        
        double usagePercent = (usedMemory / (double) maxMemory) * 100;
        
        boolean passed = usagePercent < 80; // Warn if using >80% of max memory
        
        String message = String.format("Memory usage: %.1f%% (%d MB / %d MB)",
            usagePercent, usedMemory / 1_000_000, maxMemory / 1_000_000);
        
        return new TestCase("Memory Usage", passed, message);
    }
    
    /**
     * Tests that AI doesn't throw exceptions
     * @param logic The AI logic
     * @param environment Mock environment
     * @return Test case result
     */
    private TestCase testStability(AILogic logic, MockGameEnvironment environment) {
        int exceptions = 0;
        List<String> errors = new ArrayList<>();
        
        List<GameTick> ticks = environment.getTickHistory();
        
        for (GameTick tick : ticks) {
            try {
                logic.processAiMove(tick);
            } catch (Exception e) {
                exceptions++;
                errors.add(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        
        boolean passed = exceptions == 0;
        
        String message;
        if (passed) {
            message = String.format("No exceptions in %d ticks", ticks.size());
        } else {
            message = String.format("FAIL: %d exception(s) thrown", exceptions);
        }
        
        String details = errors.isEmpty() ? null : String.join("\n", errors);
        
        return new TestCase("Stability", passed, message, details);
    }
}

// Made with Bob
