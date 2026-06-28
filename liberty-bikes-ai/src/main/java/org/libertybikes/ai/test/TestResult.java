package org.libertybikes.ai.test;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the result of running a test or test suite.
 * Contains pass/fail status, individual test cases, and detailed messages.
 */
public class TestResult {
    
    private String testName;
    private List<TestCase> testCases;
    private long executionTimeMs;
    private boolean passed;
    
    /**
     * Creates a new test result
     * @param testName Name of the test or test suite
     */
    public TestResult(String testName) {
        this.testName = testName;
        this.testCases = new ArrayList<>();
        this.passed = true;
    }
    
    /**
     * Adds a test case to this result
     * @param testCase The test case to add
     */
    public void addTestCase(TestCase testCase) {
        testCases.add(testCase);
        if (!testCase.isPassed()) {
            this.passed = false;
        }
    }
    
    /**
     * Adds multiple test cases
     * @param cases List of test cases
     */
    public void addTestCases(List<TestCase> cases) {
        for (TestCase tc : cases) {
            addTestCase(tc);
        }
    }
    
    /**
     * Adds a result from another test
     * @param result Another test result to merge
     */
    public void addResult(String category, TestResult result) {
        TestCase summary = new TestCase(
            category,
            result.isPassed(),
            result.getSummary()
        );
        addTestCase(summary);
        
        // Add all sub-cases
        testCases.addAll(result.getTestCases());
    }
    
    /**
     * Sets the execution time
     * @param timeMs Time in milliseconds
     */
    public void setExecutionTime(long timeMs) {
        this.executionTimeMs = timeMs;
    }
    
    /**
     * Gets the test name
     * @return Test name
     */
    public String getTestName() {
        return testName;
    }
    
    /**
     * Checks if all tests passed
     * @return true if all tests passed
     */
    public boolean isPassed() {
        return passed;
    }
    
    /**
     * Checks if any tests failed
     * @return true if any test failed
     */
    public boolean hasFailures() {
        return !passed;
    }
    
    /**
     * Gets all test cases
     * @return List of test cases
     */
    public List<TestCase> getTestCases() {
        return testCases;
    }
    
    /**
     * Gets only failed test cases
     * @return List of failed test cases
     */
    public List<TestCase> getFailedTests() {
        List<TestCase> failed = new ArrayList<>();
        for (TestCase tc : testCases) {
            if (!tc.isPassed()) {
                failed.add(tc);
            }
        }
        return failed;
    }
    
    /**
     * Gets the number of passed tests
     * @return Count of passed tests
     */
    public int getPassedCount() {
        int count = 0;
        for (TestCase tc : testCases) {
            if (tc.isPassed()) count++;
        }
        return count;
    }
    
    /**
     * Gets the number of failed tests
     * @return Count of failed tests
     */
    public int getFailedCount() {
        return testCases.size() - getPassedCount();
    }
    
    /**
     * Gets execution time
     * @return Execution time in milliseconds
     */
    public long getExecutionTime() {
        return executionTimeMs;
    }
    
    /**
     * Gets a summary of the test results
     * @return Summary string
     */
    public String getSummary() {
        return String.format("%d/%d tests passed", getPassedCount(), testCases.size());
    }
    
    /**
     * Generates a detailed report
     * @return Formatted report string
     */
    public String getDetailedReport() {
        StringBuilder report = new StringBuilder();
        
        report.append("=".repeat(60)).append("\n");
        report.append("Test Report: ").append(testName).append("\n");
        report.append("=".repeat(60)).append("\n");
        report.append("Status: ").append(passed ? "✅ PASS" : "❌ FAIL").append("\n");
        report.append("Tests: ").append(getPassedCount()).append("/").append(testCases.size()).append(" passed\n");
        if (executionTimeMs > 0) {
            report.append("Time: ").append(executionTimeMs).append("ms\n");
        }
        report.append("\n");
        
        // List all test cases
        for (TestCase tc : testCases) {
            report.append(tc.isPassed() ? "✅ " : "❌ ");
            report.append(tc.getName()).append("\n");
            if (tc.getMessage() != null && !tc.getMessage().isEmpty()) {
                report.append("   ").append(tc.getMessage()).append("\n");
            }
        }
        
        // Show failures in detail
        List<TestCase> failures = getFailedTests();
        if (!failures.isEmpty()) {
            report.append("\n");
            report.append("Failed Tests Details:\n");
            report.append("-".repeat(60)).append("\n");
            for (TestCase tc : failures) {
                report.append("❌ ").append(tc.getName()).append("\n");
                report.append("   ").append(tc.getMessage()).append("\n");
                if (tc.getDetails() != null) {
                    report.append("   Details: ").append(tc.getDetails()).append("\n");
                }
                report.append("\n");
            }
        }
        
        report.append("=".repeat(60)).append("\n");
        
        return report.toString();
    }
    
    /**
     * Generates a markdown report
     * @return Markdown formatted report
     */
    public String getMarkdownReport() {
        StringBuilder report = new StringBuilder();
        
        report.append("# Test Report: ").append(testName).append("\n\n");
        report.append("**Status:** ").append(passed ? "✅ PASS" : "❌ FAIL").append("\n\n");
        report.append("**Tests:** ").append(getPassedCount()).append("/").append(testCases.size()).append(" passed\n\n");
        
        if (executionTimeMs > 0) {
            report.append("**Execution Time:** ").append(executionTimeMs).append("ms\n\n");
        }
        
        report.append("## Test Results\n\n");
        for (TestCase tc : testCases) {
            report.append("- ").append(tc.isPassed() ? "✅" : "❌");
            report.append(" **").append(tc.getName()).append("**");
            if (tc.getMessage() != null && !tc.getMessage().isEmpty()) {
                report.append(": ").append(tc.getMessage());
            }
            report.append("\n");
        }
        
        List<TestCase> failures = getFailedTests();
        if (!failures.isEmpty()) {
            report.append("\n## Failed Tests\n\n");
            for (TestCase tc : failures) {
                report.append("### ❌ ").append(tc.getName()).append("\n\n");
                report.append(tc.getMessage()).append("\n\n");
                if (tc.getDetails() != null) {
                    report.append("**Details:** ").append(tc.getDetails()).append("\n\n");
                }
            }
        }
        
        return report.toString();
    }
    
    @Override
    public String toString() {
        return String.format("TestResult{name='%s', passed=%s, tests=%d/%d}",
                testName, passed, getPassedCount(), testCases.size());
    }
}

// Made with Bob
