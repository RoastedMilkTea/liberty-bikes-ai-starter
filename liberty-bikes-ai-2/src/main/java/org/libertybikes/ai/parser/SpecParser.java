package org.libertybikes.ai.parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses bot-spec.md file and extracts bot configuration into a BotSpecification object.
 * Handles markdown parsing, section extraction, and parameter validation.
 */
public class SpecParser {
    
    private static final String DEFAULT_SPEC_PATH = "liberty-bikes-ai/bot-spec.md";
    
    /**
     * Parses the bot specification from the default location
     * @return Parsed BotSpecification object
     * @throws SpecParseException if parsing fails
     */
    public BotSpecification parse() throws SpecParseException {
        return parse(DEFAULT_SPEC_PATH);
    }
    
    /**
     * Parses the bot specification from a specified file path
     * @param specFilePath Path to the bot-spec.md file
     * @return Parsed BotSpecification object
     * @throws SpecParseException if parsing fails
     */
    public BotSpecification parse(String specFilePath) throws SpecParseException {
        try {
            // Read the file
            Path path = Paths.get(specFilePath);
            if (!Files.exists(path)) {
                throw new SpecParseException("Specification file not found: " + specFilePath);
            }
            
            String content = Files.readString(path);
            
            // Parse sections
            Map<String, String> sections = extractSections(content);
            
            // Validate required sections
            validateRequiredSections(sections);
            
            // Build BotSpecification object
            return buildSpecification(sections);
            
        } catch (IOException e) {
            throw new SpecParseException("Error reading specification file: " + e.getMessage(), e);
        }
    }
    
    /**
     * Extracts markdown sections from the content
     * @param content Full markdown content
     * @return Map of section names to section content
     */
    private Map<String, String> extractSections(String content) {
        Map<String, String> sections = new HashMap<>();
        
        // Split by ## headers
        String[] parts = content.split("(?m)^## ");
        
        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];
            int newlineIndex = part.indexOf('\n');
            if (newlineIndex > 0) {
                String sectionName = part.substring(0, newlineIndex).trim();
                String sectionContent = part.substring(newlineIndex + 1).trim();
                sections.put(sectionName, sectionContent);
            }
        }
        
        return sections;
    }
    
    /**
     * Validates that all required sections are present
     * @param sections Map of parsed sections
     * @throws SpecParseException if required sections are missing
     */
    private void validateRequiredSections(Map<String, String> sections) throws SpecParseException {
        List<String> required = List.of(
            "Bot Identity",
            "Core Behavior",
            "Look-Ahead Configuration",
            "Obstacle Avoidance",
            "Risk Assessment"
        );
        
        List<String> missing = new ArrayList<>();
        for (String section : required) {
            if (!sections.containsKey(section)) {
                missing.add(section);
            }
        }
        
        if (!missing.isEmpty()) {
            throw new SpecParseException("Missing required sections: " + String.join(", ", missing));
        }
    }
    
    /**
     * Builds a BotSpecification object from parsed sections
     * @param sections Map of section names to content
     * @return Populated BotSpecification object
     * @throws SpecParseException if parsing fails
     */
    private BotSpecification buildSpecification(Map<String, String> sections) throws SpecParseException {
        BotSpecification spec = new BotSpecification();
        
        // Parse Bot Identity
        parseBotIdentity(sections.get("Bot Identity"), spec);
        
        // Parse Core Behavior
        parseCoreBehavior(sections.get("Core Behavior"), spec);
        
        // Parse Look-Ahead Configuration
        parseLookAheadConfig(sections.get("Look-Ahead Configuration"), spec);
        
        // Parse Obstacle Avoidance
        parseObstacleAvoidance(sections.get("Obstacle Avoidance"), spec);
        
        // Parse Risk Assessment
        parseRiskAssessment(sections.get("Risk Assessment"), spec);
        
        // Parse optional sections
        if (sections.containsKey("Advanced Features")) {
            parseAdvancedFeatures(sections.get("Advanced Features"), spec);
        }
        
        if (sections.containsKey("Performance Constraints")) {
            parsePerformanceConstraints(sections.get("Performance Constraints"), spec);
        }
        
        if (sections.containsKey("Expected Behaviors")) {
            parseExpectedBehaviors(sections.get("Expected Behaviors"), spec);
        }
        
        // Validate the specification
        if (!spec.isValid()) {
            throw new SpecParseException("Specification validation failed. Check required fields.");
        }
        
        return spec;
    }
    
    /**
     * Parses Bot Identity section
     */
    private void parseBotIdentity(String content, BotSpecification spec) throws SpecParseException {
        spec.setBotName(extractValue(content, "Name"));
        
        String strategyStr = extractValue(content, "Strategy Type");
        try {
            spec.setStrategyType(BotSpecification.StrategyType.valueOf(strategyStr.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new SpecParseException("Invalid strategy type: " + strategyStr);
        }
        
        spec.setVersion(extractValue(content, "Version"));
        spec.setAuthor(extractValue(content, "Author"));
    }
    
    /**
     * Parses Core Behavior section
     */
    private void parseCoreBehavior(String content, BotSpecification spec) {
        // Extract decision making strategy (text after "High-Level Approach:")
        String strategy = extractTextAfter(content, "High-Level Approach:");
        spec.setDecisionMakingStrategy(strategy);
        
        String frequency = extractTextAfter(content, "Decision Frequency:");
        spec.setDecisionFrequency(frequency);
        
        String tieBreaking = extractTextAfter(content, "Tie-Breaking:");
        spec.setTieBreaking(tieBreaking);
    }
    
    /**
     * Parses Look-Ahead Configuration section
     */
    private void parseLookAheadConfig(String content, BotSpecification spec) throws SpecParseException {
        // Extract look-ahead distance
        String distanceStr = extractValue(content, "Look-Ahead Distance");
        try {
            int distance = Integer.parseInt(distanceStr.replaceAll("[^0-9]", ""));
            spec.setLookAheadDistance(distance);
            spec.setLookAheadLimit(distance);
        } catch (NumberFormatException e) {
            throw new SpecParseException("Invalid look-ahead distance: " + distanceStr);
        }
        
        // Extract directions
        String directions = extractValue(content, "Directions to Evaluate");
        spec.setDirectionsToEvaluate(List.of(directions.split(",")));
        
        // Extract scan method
        String scanMethod = extractValue(content, "Scan Method");
        spec.setScanMethod(scanMethod);
        
        // Extract evaluation weights
        Map<String, Double> weights = new HashMap<>();
        weights.put("openSpace", extractPercentage(content, "Primary Factor"));
        weights.put("obstacleProximity", extractPercentage(content, "Secondary Factor"));
        weights.put("directionContinuity", extractPercentage(content, "Tertiary Factor"));
        spec.setEvaluationWeights(weights);
    }
    
    /**
     * Parses Obstacle Avoidance section
     */
    private void parseObstacleAvoidance(String content, BotSpecification spec) {
        // Check for obstacle types (look for checkmarks)
        List<String> obstacles = new ArrayList<>();
        if (content.contains("✅") || content.contains("[x]")) {
            if (content.contains("Fixed obstacles")) obstacles.add("FIXED");
            if (content.contains("Moving obstacles")) obstacles.add("MOVING");
            if (content.contains("Player trails")) obstacles.add("TRAILS");
            if (content.contains("Other players")) obstacles.add("PLAYERS");
            if (content.contains("Board boundaries")) obstacles.add("BOUNDARIES");
        }
        spec.setObstacleTypes(obstacles);
        
        spec.setBotSizeAwareness(content.contains("3x3"));
        spec.setCollisionPrediction(content.contains("prediction") || content.contains("Collision"));
    }
    
    /**
     * Parses Risk Assessment section
     */
    private void parseRiskAssessment(String content, BotSpecification spec) throws SpecParseException {
        // Extract risk level
        String riskStr = extractValue(content, "Level");
        try {
            spec.setRiskTolerance(BotSpecification.RiskLevel.valueOf(riskStr.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new SpecParseException("Invalid risk level: " + riskStr);
        }
        
        // Extract safety margins
        String safeDistanceStr = extractValue(content, "Minimum Safe Distance");
        try {
            int safeDistance = Integer.parseInt(safeDistanceStr.replaceAll("[^0-9]", ""));
            spec.setMinimumSafeDistance(safeDistance);
        } catch (NumberFormatException e) {
            spec.setMinimumSafeDistance(8); // default
        }
        
        String emergencyStr = extractValue(content, "Emergency Threshold");
        try {
            int emergency = Integer.parseInt(emergencyStr.replaceAll("[^0-9]", ""));
            spec.setEmergencyThreshold(emergency);
        } catch (NumberFormatException e) {
            spec.setEmergencyThreshold(3); // default
        }
        
        String fallback = extractTextAfter(content, "When All Paths Blocked:");
        spec.setFallbackBehavior(fallback);
    }
    
    /**
     * Parses Advanced Features section
     */
    private void parseAdvancedFeatures(String content, BotSpecification spec) {
        // Path scoring
        spec.setPathScoringEnabled(content.contains("Enabled:** Yes") || content.contains("Enabled:** yes"));
        String formula = extractTextAfter(content, "Scoring Formula:");
        spec.setScoringFormula(formula);
        
        // Opponent tracking
        spec.setOpponentTrackingEnabled(content.contains("Opponent Tracking") && 
                                       (content.contains("Enabled:** Yes") || content.contains("Enabled:** yes")));
        
        // Trap detection
        spec.setTrapDetectionEnabled(content.contains("Trap Detection") && 
                                    (content.contains("Enabled:** Yes") || content.contains("Enabled:** yes")));
    }
    
    /**
     * Parses Performance Constraints section
     */
    private void parsePerformanceConstraints(String content, BotSpecification spec) {
        String maxTimeStr = extractValue(content, "Max Execution Time");
        try {
            int maxTime = Integer.parseInt(maxTimeStr.replaceAll("[^0-9]", ""));
            spec.setMaxExecutionTime(maxTime);
        } catch (NumberFormatException e) {
            spec.setMaxExecutionTime(50); // default
        }
        
        // Extract optimization priorities
        List<String> priorities = new ArrayList<>();
        if (content.contains("Early termination")) priorities.add("early_termination");
        if (content.contains("Boundary checks")) priorities.add("boundary_checks");
        if (content.contains("Minimal object creation")) priorities.add("minimal_objects");
        spec.setOptimizationPriorities(priorities);
    }
    
    /**
     * Parses Expected Behaviors section for test scenarios
     */
    private void parseExpectedBehaviors(String content, BotSpecification spec) {
        // Extract test scenarios
        Pattern scenarioPattern = Pattern.compile("\\*\\*Scenario \\d+: ([^*]+)\\*\\*");
        Matcher matcher = scenarioPattern.matcher(content);
        
        while (matcher.find()) {
            String scenarioName = matcher.group(1).trim();
            int start = matcher.end();
            int end = content.indexOf("**Scenario", start);
            if (end == -1) end = content.length();
            
            String scenarioContent = content.substring(start, end);
            String setup = extractTextAfter(scenarioContent, "Setup:");
            String expected = extractTextAfter(scenarioContent, "Expected:");
            String success = extractTextAfter(scenarioContent, "Success Criteria:");
            
            spec.addTestScenario(new BotSpecification.TestScenario(
                scenarioName, setup, expected, success
            ));
        }
    }
    
    // Helper methods for extraction
    
    private String extractValue(String content, String key) {
        Pattern pattern = Pattern.compile("\\*\\*" + Pattern.quote(key) + ":\\*\\*\\s*([^\n]+)");
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        
        // Try alternative format: - **Key:** value
        pattern = Pattern.compile("-\\s*\\*\\*" + Pattern.quote(key) + ":\\*\\*\\s*([^\n]+)");
        matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        
        return "";
    }
    
    private String extractTextAfter(String content, String marker) {
        int index = content.indexOf(marker);
        if (index == -1) return "";
        
        int start = index + marker.length();
        int end = content.indexOf("\n\n", start);
        if (end == -1) end = content.indexOf("\n**", start);
        if (end == -1) end = content.length();
        
        return content.substring(start, end).trim();
    }
    
    private double extractPercentage(String content, String factor) {
        Pattern pattern = Pattern.compile(Pattern.quote(factor) + ".*?(\\d+)%");
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1)) / 100.0;
        }
        return 0.0;
    }
    
    /**
     * Custom exception for specification parsing errors
     */
    public static class SpecParseException extends Exception {
        public SpecParseException(String message) {
            super(message);
        }
        
        public SpecParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}

// Made with Bob
