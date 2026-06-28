package org.libertybikes.ai.generator;

import org.libertybikes.ai.parser.BotSpecification;
import java.util.Map;

/**
 * Generates Java code from a BotSpecification.
 * Converts natural language specifications into optimized Java implementation.
 */
public class CodeGenerator {
    
    /**
     * Generates complete Java code for the AILogic class
     * @param spec The bot specification
     * @return Generated Java code as a string
     */
    public String generateCode(BotSpecification spec) {
        StringBuilder code = new StringBuilder();
        
        // Generate processAiMove method
        code.append(generateProcessAiMove(spec));
        code.append("\n\n");
        
        // Generate helper methods
        code.append(generateHelperMethods(spec));
        
        return code.toString();
    }
    
    /**
     * Generates the main processAiMove method
     */
    private String generateProcessAiMove(BotSpecification spec) {
        StringBuilder method = new StringBuilder();
        
        method.append("    /**\n");
        method.append("     * Main AI decision-making logic.\n");
        method.append("     * Generated from bot-spec.md\n");
        method.append("     * \n");
        method.append("     * Bot: ").append(spec.getBotName()).append("\n");
        method.append("     * Strategy: ").append(spec.getStrategyType()).append("\n");
        method.append("     * \n");
        method.append("     * ").append(spec.getDecisionMakingStrategy()).append("\n");
        method.append("     * \n");
        method.append("     * @param gameTick Current game state\n");
        method.append("     * @return Direction to move\n");
        method.append("     */\n");
        method.append("    public DIRECTION processAiMove(GameTick gameTick) {\n");
        method.append("        updateBoard(gameTick);\n");
        method.append("        \n");
        
        // Add look-ahead constant
        method.append("        // Look-ahead distance from specification\n");
        method.append("        final int LOOK_AHEAD = ").append(spec.getLookAheadDistance()).append(";\n");
        method.append("        \n");
        
        // Generate direction evaluation
        method.append("        // Evaluate all directions\n");
        method.append("        int upScore = countOpenSpaces(DIRECTION.UP, LOOK_AHEAD);\n");
        method.append("        int downScore = countOpenSpaces(DIRECTION.DOWN, LOOK_AHEAD);\n");
        method.append("        int leftScore = countOpenSpaces(DIRECTION.LEFT, LOOK_AHEAD);\n");
        method.append("        int rightScore = countOpenSpaces(DIRECTION.RIGHT, LOOK_AHEAD);\n");
        method.append("        \n");
        
        // Apply evaluation weights if specified
        Map<String, Double> weights = spec.getEvaluationWeights();
        if (!weights.isEmpty() && spec.isPathScoringEnabled()) {
            method.append("        // Apply evaluation weights from specification\n");
            method.append("        upScore = applyWeights(upScore, DIRECTION.UP);\n");
            method.append("        downScore = applyWeights(downScore, DIRECTION.DOWN);\n");
            method.append("        leftScore = applyWeights(leftScore, DIRECTION.LEFT);\n");
            method.append("        rightScore = applyWeights(rightScore, DIRECTION.RIGHT);\n");
            method.append("        \n");
        }
        
        // Generate direction selection logic
        method.append("        // Choose direction with highest score\n");
        method.append("        DIRECTION bestDirection = currentDirection;\n");
        method.append("        int maxScore = -1;\n");
        method.append("        \n");
        
        // Check minimum safe distance
        int minSafe = spec.getMinimumSafeDistance();
        method.append("        // Only consider directions meeting safety threshold\n");
        method.append("        final int MIN_SAFE = ").append(minSafe).append(";\n");
        method.append("        \n");
        
        method.append("        if (upScore >= MIN_SAFE && upScore > maxScore) {\n");
        method.append("            maxScore = upScore;\n");
        method.append("            bestDirection = DIRECTION.UP;\n");
        method.append("        }\n");
        method.append("        if (downScore >= MIN_SAFE && downScore > maxScore) {\n");
        method.append("            maxScore = downScore;\n");
        method.append("            bestDirection = DIRECTION.DOWN;\n");
        method.append("        }\n");
        method.append("        if (leftScore >= MIN_SAFE && leftScore > maxScore) {\n");
        method.append("            maxScore = leftScore;\n");
        method.append("            bestDirection = DIRECTION.LEFT;\n");
        method.append("        }\n");
        method.append("        if (rightScore >= MIN_SAFE && rightScore > maxScore) {\n");
        method.append("            maxScore = rightScore;\n");
        method.append("            bestDirection = DIRECTION.RIGHT;\n");
        method.append("        }\n");
        method.append("        \n");
        
        // Fallback behavior
        int emergency = spec.getEmergencyThreshold();
        method.append("        // Fallback: if no safe path, choose least bad option\n");
        method.append("        if (maxScore < MIN_SAFE) {\n");
        method.append("            maxScore = Math.max(Math.max(upScore, downScore), Math.max(leftScore, rightScore));\n");
        method.append("            if (upScore == maxScore) bestDirection = DIRECTION.UP;\n");
        method.append("            else if (downScore == maxScore) bestDirection = DIRECTION.DOWN;\n");
        method.append("            else if (leftScore == maxScore) bestDirection = DIRECTION.LEFT;\n");
        method.append("            else bestDirection = DIRECTION.RIGHT;\n");
        method.append("        }\n");
        method.append("        \n");
        
        method.append("        currentDirection = bestDirection;\n");
        method.append("        return currentDirection;\n");
        method.append("    }\n");
        
        return method.toString();
    }
    
    /**
     * Generates helper methods
     */
    private String generateHelperMethods(BotSpecification spec) {
        StringBuilder methods = new StringBuilder();
        
        // Generate countOpenSpaces method
        methods.append(generateCountOpenSpaces(spec));
        methods.append("\n\n");
        
        // Generate isSafeSpace method
        methods.append(generateIsSafeSpace(spec));
        methods.append("\n\n");
        
        // Generate isInBounds method
        methods.append(generateIsInBounds(spec));
        
        // Generate applyWeights if path scoring is enabled
        if (spec.isPathScoringEnabled() && !spec.getEvaluationWeights().isEmpty()) {
            methods.append("\n\n");
            methods.append(generateApplyWeights(spec));
        }
        
        return methods.toString();
    }
    
    /**
     * Generates the countOpenSpaces helper method
     */
    private String generateCountOpenSpaces(BotSpecification spec) {
        StringBuilder method = new StringBuilder();
        
        method.append("    /**\n");
        method.append("     * Counts open spaces in a given direction.\n");
        method.append("     * Scans ahead and counts consecutive open spaces.\n");
        method.append("     * \n");
        method.append("     * @param direction Direction to scan\n");
        method.append("     * @param lookAhead Maximum distance to scan\n");
        method.append("     * @return Number of open spaces found\n");
        method.append("     */\n");
        method.append("    private int countOpenSpaces(DIRECTION direction, int lookAhead) {\n");
        method.append("        int openCount = 0;\n");
        method.append("        int x = currentX;\n");
        method.append("        int y = currentY;\n");
        method.append("        \n");
        method.append("        // Determine direction deltas\n");
        method.append("        int dx = 0, dy = 0;\n");
        method.append("        switch (direction) {\n");
        method.append("            case UP:\n");
        method.append("                dy = -1;\n");
        method.append("                break;\n");
        method.append("            case DOWN:\n");
        method.append("                dy = 1;\n");
        method.append("                break;\n");
        method.append("            case LEFT:\n");
        method.append("                dx = -1;\n");
        method.append("                break;\n");
        method.append("            case RIGHT:\n");
        method.append("                dx = 1;\n");
        method.append("                break;\n");
        method.append("        }\n");
        method.append("        \n");
        method.append("        // Scan ahead in the specified direction\n");
        method.append("        for (int i = 1; i <= lookAhead; i++) {\n");
        method.append("            x += dx;\n");
        method.append("            y += dy;\n");
        method.append("            \n");
        method.append("            // Check bounds\n");
        method.append("            if (!isInBounds(x, y)) {\n");
        method.append("                break;\n");
        method.append("            }\n");
        method.append("            \n");
        method.append("            // Check if space is safe (3x3 bot size)\n");
        method.append("            if (!isSafeSpace(x, y)) {\n");
        method.append("                break;\n");
        method.append("            }\n");
        method.append("            \n");
        method.append("            openCount++;\n");
        method.append("        }\n");
        method.append("        \n");
        method.append("        return openCount;\n");
        method.append("    }\n");
        
        return method.toString();
    }
    
    /**
     * Generates the isSafeSpace helper method
     */
    private String generateIsSafeSpace(BotSpecification spec) {
        StringBuilder method = new StringBuilder();
        
        method.append("    /**\n");
        method.append("     * Checks if a position is safe for the 3x3 bot.\n");
        method.append("     * All 9 squares must be open.\n");
        method.append("     * \n");
        method.append("     * @param centerX X coordinate of bot center\n");
        method.append("     * @param centerY Y coordinate of bot center\n");
        method.append("     * @return true if all 9 squares are open\n");
        method.append("     */\n");
        method.append("    private boolean isSafeSpace(int centerX, int centerY) {\n");
        method.append("        // Check all 9 squares of the 3x3 bot\n");
        method.append("        for (int dx = -1; dx <= 1; dx++) {\n");
        method.append("            for (int dy = -1; dy <= 1; dy++) {\n");
        method.append("                int checkX = centerX + dx;\n");
        method.append("                int checkY = centerY + dy;\n");
        method.append("                \n");
        method.append("                // Boundary check\n");
        method.append("                if (checkX < 0 || checkX >= BOARD_SIZE || \n");
        method.append("                    checkY < 0 || checkY >= BOARD_SIZE) {\n");
        method.append("                    return false;\n");
        method.append("                }\n");
        method.append("                \n");
        method.append("                // Check if space is occupied\n");
        method.append("                GAME_SLOT slot = gameBoard[checkX][checkY];\n");
        method.append("                if (slot != GAME_SLOT.OPEN) {\n");
        method.append("                    return false;\n");
        method.append("                }\n");
        method.append("            }\n");
        method.append("        }\n");
        method.append("        return true;\n");
        method.append("    }\n");
        
        return method.toString();
    }
    
    /**
     * Generates the isInBounds helper method
     */
    private String generateIsInBounds(BotSpecification spec) {
        StringBuilder method = new StringBuilder();
        
        int margin = spec.getBoundaryMargin();
        
        method.append("    /**\n");
        method.append("     * Checks if a position is within board boundaries.\n");
        method.append("     * Accounts for 3x3 bot size");
        if (margin > 0) {
            method.append(" and ").append(margin).append("-space margin");
        }
        method.append(".\n");
        method.append("     * \n");
        method.append("     * @param x X coordinate\n");
        method.append("     * @param y Y coordinate\n");
        method.append("     * @return true if position is valid\n");
        method.append("     */\n");
        method.append("    private boolean isInBounds(int x, int y) {\n");
        method.append("        // Bot is 3x3, need margin for all squares\n");
        method.append("        return x >= ").append(1 + margin).append(" && x < BOARD_SIZE - ").append(1 + margin).append(" && \n");
        method.append("               y >= ").append(1 + margin).append(" && y < BOARD_SIZE - ").append(1 + margin).append(";\n");
        method.append("    }\n");
        
        return method.toString();
    }
    
    /**
     * Generates the applyWeights helper method for path scoring
     */
    private String generateApplyWeights(BotSpecification spec) {
        StringBuilder method = new StringBuilder();
        Map<String, Double> weights = spec.getEvaluationWeights();
        
        method.append("    /**\n");
        method.append("     * Applies evaluation weights to path score.\n");
        method.append("     * Weights from specification:\n");
        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            method.append("     * - ").append(entry.getKey()).append(": ").append(entry.getValue() * 100).append("%\n");
        }
        method.append("     * \n");
        method.append("     * @param baseScore Base open space count\n");
        method.append("     * @param direction Direction being evaluated\n");
        method.append("     * @return Weighted score\n");
        method.append("     */\n");
        method.append("    private int applyWeights(int baseScore, DIRECTION direction) {\n");
        method.append("        double score = baseScore;\n");
        method.append("        \n");
        
        // Apply open space weight
        Double openWeight = weights.get("openSpace");
        if (openWeight != null) {
            method.append("        // Apply open space weight\n");
            method.append("        score *= ").append(openWeight).append(";\n");
            method.append("        \n");
        }
        
        // Add direction continuity bonus
        Double continuityWeight = weights.get("directionContinuity");
        if (continuityWeight != null && continuityWeight > 0) {
            method.append("        // Bonus for maintaining current direction\n");
            method.append("        if (direction == currentDirection) {\n");
            method.append("            score += baseScore * ").append(continuityWeight).append(";\n");
            method.append("        }\n");
            method.append("        \n");
        }
        
        method.append("        return (int) Math.round(score);\n");
        method.append("    }\n");
        
        return method.toString();
    }
    
    /**
     * Generates documentation comment for the generated code
     */
    public String generateDocumentation(BotSpecification spec) {
        StringBuilder doc = new StringBuilder();
        
        doc.append("/**\n");
        doc.append(" * AI Bot: ").append(spec.getBotName()).append("\n");
        doc.append(" * Strategy: ").append(spec.getStrategyType()).append("\n");
        doc.append(" * Version: ").append(spec.getVersion()).append("\n");
        doc.append(" * \n");
        doc.append(" * Generated from bot-spec.md\n");
        doc.append(" * \n");
        doc.append(" * Configuration:\n");
        doc.append(" * - Look-ahead: ").append(spec.getLookAheadDistance()).append(" spaces\n");
        doc.append(" * - Risk tolerance: ").append(spec.getRiskTolerance()).append("\n");
        doc.append(" * - Min safe distance: ").append(spec.getMinimumSafeDistance()).append(" spaces\n");
        doc.append(" * \n");
        doc.append(" * Strategy: ").append(spec.getDecisionMakingStrategy()).append("\n");
        doc.append(" */\n");
        
        return doc.toString();
    }
}

// Made with Bob
