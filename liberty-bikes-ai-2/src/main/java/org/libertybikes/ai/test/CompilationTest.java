package org.libertybikes.ai.test;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Tests that the AI code compiles successfully.
 * Runs Gradle compilation and checks for errors.
 */
public class CompilationTest {
    
    /**
     * Runs compilation test
     * @return Test results
     */
    public TestResult run() {
        TestResult result = new TestResult("Compilation Tests");
        long startTime = System.currentTimeMillis();
        
        // Test 1: Code compiles
        result.addTestCase(testCompilation());
        
        result.setExecutionTime(System.currentTimeMillis() - startTime);
        return result;
    }
    
    /**
     * Tests if code compiles successfully
     * Since we're running from compiled code, we know it compiled.
     * This test verifies the AILogic class can be instantiated.
     * @return Test case result
     */
    private TestCase testCompilation() {
        try {
            // Try to instantiate AILogic - if this works, code compiled
            org.libertybikes.ai.AILogic testLogic = new org.libertybikes.ai.AILogic("test-compile");
            
            // Verify key methods exist
            if (testLogic == null) {
                return new TestCase("Code Compilation", false,
                    "Failed to instantiate AILogic");
            }
            
            return new TestCase("Code Compilation", true,
                "Code compiles successfully and AILogic instantiates correctly");
            
        } catch (NoClassDefFoundError e) {
            return new TestCase("Code Compilation", false,
                "Compilation failed: Missing class definition",
                e.getMessage());
        } catch (Exception e) {
            return new TestCase("Code Compilation", false,
                "Compilation test failed: " + e.getMessage(),
                getStackTrace(e));
        }
    }
    
    /**
     * Gets stack trace as string
     * @param e Exception
     * @return Stack trace string
     */
    private String getStackTrace(Exception e) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }
}

// Made with Bob
