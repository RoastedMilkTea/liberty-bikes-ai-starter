package org.libertybikes.ai.test;

/**
 * Represents a single test case with pass/fail status and details.
 */
public class TestCase {
    
    private String name;
    private boolean passed;
    private String message;
    private String details;
    private long executionTimeMs;
    
    /**
     * Creates a test case
     * @param name Test case name
     * @param passed Whether the test passed
     */
    public TestCase(String name, boolean passed) {
        this(name, passed, null);
    }
    
    /**
     * Creates a test case with a message
     * @param name Test case name
     * @param passed Whether the test passed
     * @param message Additional message
     */
    public TestCase(String name, boolean passed, String message) {
        this.name = name;
        this.passed = passed;
        this.message = message;
    }
    
    /**
     * Creates a test case with message and details
     * @param name Test case name
     * @param passed Whether the test passed
     * @param message Short message
     * @param details Detailed information
     */
    public TestCase(String name, boolean passed, String message, String details) {
        this.name = name;
        this.passed = passed;
        this.message = message;
        this.details = details;
    }
    
    /**
     * Gets the test name
     * @return Test name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Checks if test passed
     * @return true if passed
     */
    public boolean isPassed() {
        return passed;
    }
    
    /**
     * Gets the message
     * @return Message string
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Sets the message
     * @param message Message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }
    
    /**
     * Gets detailed information
     * @return Details string
     */
    public String getDetails() {
        return details;
    }
    
    /**
     * Sets detailed information
     * @param details Details to set
     */
    public void setDetails(String details) {
        this.details = details;
    }
    
    /**
     * Gets execution time
     * @return Time in milliseconds
     */
    public long getExecutionTime() {
        return executionTimeMs;
    }
    
    /**
     * Sets execution time
     * @param timeMs Time in milliseconds
     */
    public void setExecutionTime(long timeMs) {
        this.executionTimeMs = timeMs;
    }
    
    @Override
    public String toString() {
        return String.format("TestCase{name='%s', passed=%s, message='%s'}",
                name, passed, message);
    }
}

// Made with Bob
