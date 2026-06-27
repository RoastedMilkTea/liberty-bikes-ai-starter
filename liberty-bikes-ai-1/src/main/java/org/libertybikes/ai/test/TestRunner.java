package org.libertybikes.ai.test;

import org.libertybikes.ai.AILogic;

/**
 * Orchestrates all tests for AI bot validation.
 * Runs compilation, behavioral, performance, and scenario tests.
 */
public class TestRunner {
    
    private static final int DEFAULT_TEST_TICKS = 100;
    
    /**
     * Runs all tests on an AILogic instance
     * @param logic The AI logic to test
     * @return Combined test results
     */
    public TestResult runAllTests(AILogic logic) {
        return runAllTests(logic, DEFAULT_TEST_TICKS);
    }
    
    /**
     * Runs all tests with specified number of ticks
     * @param logic The AI logic to test
     * @param numTicks Number of ticks to simulate
     * @return Combined test results
     */
    public TestResult runAllTests(AILogic logic, int numTicks) {
        TestResult overallResult = new TestResult("Complete Test Suite");
        long startTime = System.currentTimeMillis();
        
        System.out.println("=".repeat(60));
        System.out.println("Running Liberty Bikes AI Test Suite");
        System.out.println("=".repeat(60));
        
        // Step 1: Compilation Test
        System.out.println("\n[1/3] Running Compilation Tests...");
        CompilationTest compilationTest = new CompilationTest();
        TestResult compResult = compilationTest.run();
        overallResult.addResult("Compilation", compResult);
        
        if (!compResult.isPassed()) {
            System.out.println("❌ Compilation failed. Stopping tests.");
            overallResult.setExecutionTime(System.currentTimeMillis() - startTime);
            return overallResult;
        }
        System.out.println("✅ Compilation passed");
        
        // Step 2: Behavioral Tests
        System.out.println("\n[2/3] Running Behavioral Tests...");
        MockGameEnvironment env = new MockGameEnvironment();
        env.addBot(logic);
        env.runTicks(numTicks);
        
        BehaviorTest behaviorTest = new BehaviorTest();
        TestResult behaviorResult = behaviorTest.run(logic, env);
        overallResult.addResult("Behavior", behaviorResult);
        
        if (behaviorResult.isPassed()) {
            System.out.println("✅ Behavioral tests passed");
        } else {
            System.out.println("❌ Behavioral tests failed");
        }
        
        // Step 3: Performance Tests
        System.out.println("\n[3/3] Running Performance Tests...");
        PerformanceTest perfTest = new PerformanceTest();
        TestResult perfResult = perfTest.run(logic, env);
        overallResult.addResult("Performance", perfResult);
        
        if (perfResult.isPassed()) {
            System.out.println("✅ Performance tests passed");
        } else {
            System.out.println("❌ Performance tests failed");
        }
        
        overallResult.setExecutionTime(System.currentTimeMillis() - startTime);
        
        // Print summary
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Test Summary");
        System.out.println("=".repeat(60));
        System.out.println("Overall Status: " + (overallResult.isPassed() ? "✅ PASS" : "❌ FAIL"));
        System.out.println("Tests Passed: " + overallResult.getPassedCount() + "/" + overallResult.getTestCases().size());
        System.out.println("Execution Time: " + overallResult.getExecutionTime() + "ms");
        System.out.println("=".repeat(60));
        
        return overallResult;
    }
    
    /**
     * Runs tests and generates a report file
     * @param logic The AI logic to test
     * @param reportPath Path to save the report
     * @return Test results
     */
    public TestResult runAndReport(AILogic logic, String reportPath) {
        TestResult result = runAllTests(logic);
        
        try {
            java.nio.file.Files.writeString(
                java.nio.file.Paths.get(reportPath),
                result.getMarkdownReport()
            );
            System.out.println("\n📄 Report saved to: " + reportPath);
        } catch (java.io.IOException e) {
            System.err.println("Failed to save report: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Quick test - runs minimal tests for fast feedback
     * @param logic The AI logic to test
     * @return Test results
     */
    public TestResult quickTest(AILogic logic) {
        return runAllTests(logic, 50); // Fewer ticks for speed
    }
    
    /**
     * Main method for standalone testing
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        System.out.println("Liberty Bikes AI Test Runner");
        System.out.println("Testing current AILogic implementation...\n");
        
        try {
            AILogic logic = new AILogic("test-bot");
            TestRunner runner = new TestRunner();
            TestResult result = runner.runAndReport(logic, "test-report.md");
            
            // Exit with appropriate code
            System.exit(result.isPassed() ? 0 : 1);
            
        } catch (Exception e) {
            System.err.println("Test execution failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(2);
        }
    }
}

// Made with Bob
