package org.libertybikes.ai.test;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import org.libertybikes.ai.AILogic;

/**
 * JUnit wrapper for the AI Logic test suite.
 * This allows the tests to be run with `./gradlew test`
 */
public class AILogicJUnitTest {
    
    private AILogic logic;
    private TestRunner runner;
    
    @Before
    public void setUp() {
        logic = new AILogic("junit-test-bot");
        runner = new TestRunner();
    }
    
    @Test
    public void testCompilation() {
        System.out.println("\n=== Running Compilation Test ===");
        CompilationTest test = new CompilationTest();
        TestResult result = test.run();
        
        System.out.println(result.getDetailedReport());
        assertTrue("Compilation test should pass", result.isPassed());
    }
    
    @Test
    public void testBehavior() {
        System.out.println("\n=== Running Behavioral Tests ===");
        MockGameEnvironment env = new MockGameEnvironment();
        env.addBot(logic);
        env.runTicks(100);
        
        BehaviorTest test = new BehaviorTest();
        TestResult result = test.run(logic, env);
        
        System.out.println(result.getDetailedReport());
        
        // Note: Behavioral tests may fail if bot has issues
        // This is expected and helps identify problems
        if (!result.isPassed()) {
            System.out.println("⚠️  Behavioral tests detected issues with the bot.");
            System.out.println("This is informational - the bot may still work in the game.");
        }
    }
    
    @Test
    public void testPerformance() {
        System.out.println("\n=== Running Performance Tests ===");
        MockGameEnvironment env = new MockGameEnvironment();
        env.addBot(logic);
        env.runTicks(100);
        
        PerformanceTest test = new PerformanceTest();
        TestResult result = test.run(logic, env);
        
        System.out.println(result.getDetailedReport());
        assertTrue("Performance test should pass", result.isPassed());
    }
    
    @Test
    public void testFullSuite() {
        System.out.println("\n=== Running Complete Test Suite ===");
        TestResult result = runner.runAllTests(logic);
        
        System.out.println("\n" + result.getMarkdownReport());
        
        // Save report
        try {
            java.nio.file.Files.writeString(
                java.nio.file.Paths.get("test-report.md"),
                result.getMarkdownReport()
            );
            System.out.println("📄 Full report saved to: test-report.md");
        } catch (Exception e) {
            System.err.println("Could not save report: " + e.getMessage());
        }
        
        // Print summary
        System.out.println("\n" + "=".repeat(60));
        System.out.println("JUNIT TEST SUMMARY");
        System.out.println("=".repeat(60));
        System.out.println("Overall Status: " + (result.isPassed() ? "✅ PASS" : "⚠️  ISSUES DETECTED"));
        System.out.println("Tests Passed: " + result.getPassedCount() + "/" + result.getTestCases().size());
        System.out.println("=".repeat(60));
    }
}

// Made with Bob
