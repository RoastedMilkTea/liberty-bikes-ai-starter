package org.libertybikes.ai.parser;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Data model representing a parsed bot specification from bot-spec.md.
 * Contains all configuration and behavior parameters for bot code generation.
 */
public class BotSpecification {
    
    // Bot Identity
    private String botName;
    private StrategyType strategyType;
    private String version;
    private String author;
    
    // Core Behavior
    private String decisionMakingStrategy;
    private String decisionFrequency;
    private String tieBreaking;
    
    // Look-Ahead Configuration
    private int lookAheadDistance;
    private List<String> directionsToEvaluate;
    private String scanMethod;
    
    // Evaluation Criteria
    private Map<String, Double> evaluationWeights;
    
    // Obstacle Avoidance
    private List<String> obstacleTypes;
    private boolean botSizeAwareness;
    private int boundaryMargin;
    private boolean collisionPrediction;
    
    // Risk Assessment
    private RiskLevel riskTolerance;
    private int minimumSafeDistance;
    private int emergencyThreshold;
    private String fallbackBehavior;
    
    // Advanced Features
    private boolean pathScoringEnabled;
    private String scoringFormula;
    private boolean opponentTrackingEnabled;
    private String opponentStrategy;
    private boolean trapDetectionEnabled;
    private String trapDetectionMethod;
    
    // Performance Constraints
    private int maxExecutionTime;
    private int lookAheadLimit;
    private List<String> optimizationPriorities;
    
    // Test Scenarios
    private List<TestScenario> testScenarios;
    
    // Implementation Notes
    private List<String> helperMethodsNeeded;
    private String codeStylePreference;
    
    /**
     * Strategy type enumeration
     */
    public enum StrategyType {
        DEFENSIVE,
        AGGRESSIVE,
        BALANCED,
        CUSTOM
    }
    
    /**
     * Risk level enumeration
     */
    public enum RiskLevel {
        LOW,
        MEDIUM,
        HIGH
    }
    
    /**
     * Test scenario data structure
     */
    public static class TestScenario {
        private String name;
        private String setup;
        private String expected;
        private String successCriteria;
        
        public TestScenario(String name, String setup, String expected, String successCriteria) {
            this.name = name;
            this.setup = setup;
            this.expected = expected;
            this.successCriteria = successCriteria;
        }
        
        // Getters
        public String getName() { return name; }
        public String getSetup() { return setup; }
        public String getExpected() { return expected; }
        public String getSuccessCriteria() { return successCriteria; }
    }
    
    /**
     * Constructor with default values
     */
    public BotSpecification() {
        this.botName = "UnnamedBot";
        this.strategyType = StrategyType.BALANCED;
        this.version = "1.0.0";
        this.author = "Unknown";
        this.lookAheadDistance = 15;
        this.directionsToEvaluate = new ArrayList<>();
        this.evaluationWeights = new HashMap<>();
        this.obstacleTypes = new ArrayList<>();
        this.riskTolerance = RiskLevel.MEDIUM;
        this.minimumSafeDistance = 8;
        this.emergencyThreshold = 3;
        this.maxExecutionTime = 50;
        this.testScenarios = new ArrayList<>();
        this.helperMethodsNeeded = new ArrayList<>();
        this.optimizationPriorities = new ArrayList<>();
    }
    
    // Getters and Setters
    
    public String getBotName() {
        return botName;
    }
    
    public void setBotName(String botName) {
        this.botName = botName;
    }
    
    public StrategyType getStrategyType() {
        return strategyType;
    }
    
    public void setStrategyType(StrategyType strategyType) {
        this.strategyType = strategyType;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getDecisionMakingStrategy() {
        return decisionMakingStrategy;
    }
    
    public void setDecisionMakingStrategy(String decisionMakingStrategy) {
        this.decisionMakingStrategy = decisionMakingStrategy;
    }
    
    public String getDecisionFrequency() {
        return decisionFrequency;
    }
    
    public void setDecisionFrequency(String decisionFrequency) {
        this.decisionFrequency = decisionFrequency;
    }
    
    public String getTieBreaking() {
        return tieBreaking;
    }
    
    public void setTieBreaking(String tieBreaking) {
        this.tieBreaking = tieBreaking;
    }
    
    public int getLookAheadDistance() {
        return lookAheadDistance;
    }
    
    public void setLookAheadDistance(int lookAheadDistance) {
        this.lookAheadDistance = lookAheadDistance;
    }
    
    public List<String> getDirectionsToEvaluate() {
        return directionsToEvaluate;
    }
    
    public void setDirectionsToEvaluate(List<String> directionsToEvaluate) {
        this.directionsToEvaluate = directionsToEvaluate;
    }
    
    public String getScanMethod() {
        return scanMethod;
    }
    
    public void setScanMethod(String scanMethod) {
        this.scanMethod = scanMethod;
    }
    
    public Map<String, Double> getEvaluationWeights() {
        return evaluationWeights;
    }
    
    public void setEvaluationWeights(Map<String, Double> evaluationWeights) {
        this.evaluationWeights = evaluationWeights;
    }
    
    public List<String> getObstacleTypes() {
        return obstacleTypes;
    }
    
    public void setObstacleTypes(List<String> obstacleTypes) {
        this.obstacleTypes = obstacleTypes;
    }
    
    public boolean isBotSizeAwareness() {
        return botSizeAwareness;
    }
    
    public void setBotSizeAwareness(boolean botSizeAwareness) {
        this.botSizeAwareness = botSizeAwareness;
    }
    
    public int getBoundaryMargin() {
        return boundaryMargin;
    }
    
    public void setBoundaryMargin(int boundaryMargin) {
        this.boundaryMargin = boundaryMargin;
    }
    
    public boolean isCollisionPrediction() {
        return collisionPrediction;
    }
    
    public void setCollisionPrediction(boolean collisionPrediction) {
        this.collisionPrediction = collisionPrediction;
    }
    
    public RiskLevel getRiskTolerance() {
        return riskTolerance;
    }
    
    public void setRiskTolerance(RiskLevel riskTolerance) {
        this.riskTolerance = riskTolerance;
    }
    
    public int getMinimumSafeDistance() {
        return minimumSafeDistance;
    }
    
    public void setMinimumSafeDistance(int minimumSafeDistance) {
        this.minimumSafeDistance = minimumSafeDistance;
    }
    
    public int getEmergencyThreshold() {
        return emergencyThreshold;
    }
    
    public void setEmergencyThreshold(int emergencyThreshold) {
        this.emergencyThreshold = emergencyThreshold;
    }
    
    public String getFallbackBehavior() {
        return fallbackBehavior;
    }
    
    public void setFallbackBehavior(String fallbackBehavior) {
        this.fallbackBehavior = fallbackBehavior;
    }
    
    public boolean isPathScoringEnabled() {
        return pathScoringEnabled;
    }
    
    public void setPathScoringEnabled(boolean pathScoringEnabled) {
        this.pathScoringEnabled = pathScoringEnabled;
    }
    
    public String getScoringFormula() {
        return scoringFormula;
    }
    
    public void setScoringFormula(String scoringFormula) {
        this.scoringFormula = scoringFormula;
    }
    
    public boolean isOpponentTrackingEnabled() {
        return opponentTrackingEnabled;
    }
    
    public void setOpponentTrackingEnabled(boolean opponentTrackingEnabled) {
        this.opponentTrackingEnabled = opponentTrackingEnabled;
    }
    
    public String getOpponentStrategy() {
        return opponentStrategy;
    }
    
    public void setOpponentStrategy(String opponentStrategy) {
        this.opponentStrategy = opponentStrategy;
    }
    
    public boolean isTrapDetectionEnabled() {
        return trapDetectionEnabled;
    }
    
    public void setTrapDetectionEnabled(boolean trapDetectionEnabled) {
        this.trapDetectionEnabled = trapDetectionEnabled;
    }
    
    public String getTrapDetectionMethod() {
        return trapDetectionMethod;
    }
    
    public void setTrapDetectionMethod(String trapDetectionMethod) {
        this.trapDetectionMethod = trapDetectionMethod;
    }
    
    public int getMaxExecutionTime() {
        return maxExecutionTime;
    }
    
    public void setMaxExecutionTime(int maxExecutionTime) {
        this.maxExecutionTime = maxExecutionTime;
    }
    
    public int getLookAheadLimit() {
        return lookAheadLimit;
    }
    
    public void setLookAheadLimit(int lookAheadLimit) {
        this.lookAheadLimit = lookAheadLimit;
    }
    
    public List<String> getOptimizationPriorities() {
        return optimizationPriorities;
    }
    
    public void setOptimizationPriorities(List<String> optimizationPriorities) {
        this.optimizationPriorities = optimizationPriorities;
    }
    
    public List<TestScenario> getTestScenarios() {
        return testScenarios;
    }
    
    public void setTestScenarios(List<TestScenario> testScenarios) {
        this.testScenarios = testScenarios;
    }
    
    public void addTestScenario(TestScenario scenario) {
        this.testScenarios.add(scenario);
    }
    
    public List<String> getHelperMethodsNeeded() {
        return helperMethodsNeeded;
    }
    
    public void setHelperMethodsNeeded(List<String> helperMethodsNeeded) {
        this.helperMethodsNeeded = helperMethodsNeeded;
    }
    
    public String getCodeStylePreference() {
        return codeStylePreference;
    }
    
    public void setCodeStylePreference(String codeStylePreference) {
        this.codeStylePreference = codeStylePreference;
    }
    
    /**
     * Validates that all required fields are set
     * @return true if specification is valid
     */
    public boolean isValid() {
        return botName != null && !botName.isEmpty() &&
               strategyType != null &&
               lookAheadDistance > 0 && lookAheadDistance <= 30 &&
               minimumSafeDistance > 0 &&
               emergencyThreshold > 0 &&
               decisionMakingStrategy != null && !decisionMakingStrategy.isEmpty();
    }
    
    /**
     * Gets a summary of the specification
     * @return String summary
     */
    @Override
    public String toString() {
        return String.format("BotSpecification{name='%s', strategy=%s, lookAhead=%d, risk=%s, safeDistance=%d}",
                botName, strategyType, lookAheadDistance, riskTolerance, minimumSafeDistance);
    }
}

// Made with Bob
