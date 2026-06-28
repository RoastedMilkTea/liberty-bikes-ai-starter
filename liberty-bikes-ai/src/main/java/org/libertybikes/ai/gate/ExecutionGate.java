package org.libertybikes.ai.gate;

import org.libertybikes.ai.AILogic;
import org.libertybikes.ai.test.TestRunner;
import org.libertybikes.ai.test.TestResult;

/**
 * Execution gate that validates bot before allowing game execution.
 * Blocks bots that fail behavioral or performance tests.
 */
public class ExecutionGate {
    
    private static final String TEST_BOT_ID = "execution-gate-test";
    
    /**
     * Checks if bot is allowed to execute
     * @return true if all tests pass
     */
    public static boolean allowExecution() {
        return allowExecution(false);
    }
    
    /**
     * Checks if bot is allowed to execute
     * @param verbose Print detailed output
     * @return true if all tests pass
     */
    public static boolean allowExecution(boolean verbose) {
        if (verbose) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("EXECUTION GATE: Validating Bot");
            System.out.println("=".repeat(60));
        }
        
        try {
            // Create test instance of AILogic
            AILogic logic = new AILogic(TEST_BOT_ID);
            
            // Run test suite
            TestRunner runner = new TestRunner();
            TestResult result = runner.runAllTests(logic);
            
            if (result.isPassed()) {
                if (verbose) {
                    System.out.println("\n✅ All tests passed. Bot is ready for execution.");
                    System.out.println("Tests: " + result.getPassedCount() + "/" + result.getTestCases().size() + " passed");
                    System.out.println("=".repeat(60) + "\n");
                }
                return true;
            } else {
                System.err.println("\n❌ EXECUTION BLOCKED: Tests failed");
                System.err.println("=".repeat(60));
                System.err.println(result.getDetailedReport());
                System.err.println("\nPlease fix the issues above and restart the server.");
                System.err.println("=".repeat(60) + "\n");
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("\n❌ EXECUTION BLOCKED: Test execution failed");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Quick validation (fewer tests for faster startup)
     * @return true if basic tests pass
     */
    public static boolean quickValidation() {
        try {
            AILogic logic = new AILogic(TEST_BOT_ID);
            TestRunner runner = new TestRunner();
            TestResult result = runner.quickTest(logic);
            
            if (!result.isPassed()) {
                System.err.println("❌ Quick validation failed. Run full tests for details.");
            }
            
            return result.isPassed();
            
        } catch (Exception e) {
            System.err.println("❌ Quick validation error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Validates and generates report
     * @param reportPath Path to save report
     * @return true if tests pass
     */
    public static boolean validateAndReport(String reportPath) {
        try {
            AILogic logic = new AILogic(TEST_BOT_ID);
            TestRunner runner = new TestRunner();
            TestResult result = runner.runAndReport(logic, reportPath);
            
            return result.isPassed();
            
        } catch (Exception e) {
            System.err.println("❌ Validation error: " + e.getMessage());
            return false;
        }
    }
}

// Made with Bob
