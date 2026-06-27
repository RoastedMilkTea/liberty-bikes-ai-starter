package org.libertybikes.ai.injector;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Injects generated code into AILogic.java.
 * Uses string-based replacement to update the processAiMove method and helper methods.
 */
public class CodeInjector {
    
    private static final String DEFAULT_AILOGIC_PATH = "liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java";
    
    /**
     * Injects generated code into AILogic.java
     * @param generatedCode The generated code (methods)
     * @return true if successful
     * @throws IOException if file operations fail
     */
    public boolean injectCode(String generatedCode) throws IOException {
        return injectCode(generatedCode, DEFAULT_AILOGIC_PATH);
    }
    
    /**
     * Injects generated code into specified file
     * @param generatedCode The generated code
     * @param targetFilePath Path to AILogic.java
     * @return true if successful
     * @throws IOException if file operations fail
     */
    public boolean injectCode(String generatedCode, String targetFilePath) throws IOException {
        Path path = Paths.get(targetFilePath);
        
        if (!Files.exists(path)) {
            throw new IOException("Target file not found: " + targetFilePath);
        }
        
        // Read current file
        String currentContent = Files.readString(path);
        
        // Replace processAiMove method and helper methods
        String updatedContent = replaceGeneratedMethods(currentContent, generatedCode);
        
        // Write back
        Files.writeString(path, updatedContent);
        
        return true;
    }
    
    /**
     * Replaces the processAiMove method and generated helper methods
     * @param currentContent Current file content
     * @param generatedCode Generated code to inject
     * @return Updated content
     */
    private String replaceGeneratedMethods(String currentContent, String generatedCode) {
        // Find the processAiMove method
        Pattern processAiMovePattern = Pattern.compile(
            "(\\s+/\\*\\*[^*]*\\*+(?:[^/*][^*]*\\*+)*/\\s+public DIRECTION processAiMove\\(GameTick gameTick\\)\\s*\\{)" +
            "([^}]*(?:\\{[^}]*\\}[^}]*)*)" +
            "(\\})",
            Pattern.DOTALL
        );
        
        Matcher matcher = processAiMovePattern.matcher(currentContent);
        
        if (!matcher.find()) {
            // Fallback: simpler pattern
            Pattern simplePattern = Pattern.compile(
                "(public DIRECTION processAiMove\\(GameTick gameTick\\)\\s*\\{)" +
                "([^}]*(?:\\{[^}]*\\}[^}]*)*)" +
                "(\\})",
                Pattern.DOTALL
            );
            matcher = simplePattern.matcher(currentContent);
            
            if (!matcher.find()) {
                throw new RuntimeException("Could not find processAiMove method in AILogic.java");
            }
        }
        
        // Extract the method signature and find where to insert
        int methodStart = matcher.start();
        int methodEnd = matcher.end();
        
        // Find the end of all generated helper methods (before core utility methods marker)
        int helperMethodsEnd = currentContent.indexOf("// ========== CORE UTILITY METHODS", methodEnd);
        if (helperMethodsEnd == -1) {
            helperMethodsEnd = methodEnd;
        }
        
        // Build the replacement
        StringBuilder replacement = new StringBuilder();
        replacement.append(generatedCode);
        replacement.append("\n\n");
        
        // Replace from method start to helper methods end
        String before = currentContent.substring(0, methodStart);
        String after = currentContent.substring(helperMethodsEnd);
        
        return before + replacement.toString() + after;
    }
    
    /**
     * Creates a backup of the current AILogic.java
     * @param targetFilePath Path to AILogic.java
     * @return Path to backup file
     * @throws IOException if backup fails
     */
    public Path createBackup(String targetFilePath) throws IOException {
        Path source = Paths.get(targetFilePath);
        Path backup = Paths.get(targetFilePath + ".backup");
        
        Files.copy(source, backup, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        
        return backup;
    }
    
    /**
     * Restores from backup
     * @param targetFilePath Path to AILogic.java
     * @throws IOException if restore fails
     */
    public void restoreFromBackup(String targetFilePath) throws IOException {
        Path backup = Paths.get(targetFilePath + ".backup");
        Path target = Paths.get(targetFilePath);
        
        if (!Files.exists(backup)) {
            throw new IOException("Backup file not found: " + backup);
        }
        
        Files.copy(backup, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
}

// Made with Bob
