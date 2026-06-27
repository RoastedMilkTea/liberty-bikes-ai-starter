package org.libertybikes.ai;

import org.libertybikes.ai.parser.SpecParser;
import org.libertybikes.ai.parser.BotSpecification;
import org.libertybikes.ai.generator.CodeGenerator;
import org.libertybikes.ai.injector.CodeInjector;
import org.libertybikes.ai.gate.ExecutionGate;
import org.libertybikes.ai.test.TestRunner;
import org.libertybikes.ai.test.TestResult;

/**
 * Main orchestrator for the spec-driven bot building process.
 * Coordinates parsing, generation, injection, and testing.
 */
public class BotBuilder {
    
    private static final String DEFAULT_SPEC_PATH = "liberty-bikes-ai/bot-spec.md";
    private static final String DEFAULT_AILOGIC_PATH = "liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java";
    
    /**
     * Builds a bot from the default specification file
     * @return true if successful
     */
    public boolean buildFromSpec() {
        return buildFromSpec(DEFAULT_SPEC_PATH);
    }
    
    /**
     * Builds a bot from a specification file
     * @param specPath Path to bot-spec.md
     * @return true if successful
     */
    public boolean buildFromSpec(String specPath) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Liberty Bikes AI Bot Builder");
        System.out.println("=".repeat(60));
        
        try {
            // Step 1: Parse specification
            System.out.println("\n[1/5] Parsing specification...");
            SpecParser parser = new SpecParser();
            BotSpecification spec = parser.parse(specPath);
            System.out.println("✅ Specification parsed: " + spec.getBotName());
            System.out.println("    Strategy: " + spec.getStrategyType());
            System.out.println("    Look-ahead: " + spec.getLookAheadDistance() + " spaces");
            
            // Step 2: Generate code
            System.out.println("\n[2/5] Generating code...");
            CodeGenerator generator = new CodeGenerator();
            String generatedCode = generator.generateCode(spec);
            System.out.println("✅ Code generated (" + countLines(generatedCode) + " lines)");
            
            // Step 3: Inject code
            System.out.println("\n[3/5] Injecting code into AILogic.java...");
            CodeInjector injector = new CodeInjector();
            injector.createBackup(DEFAULT_AILOGIC_PATH);
            injector.injectCode(generatedCode, DEFAULT_AILOGIC_PATH);
            System.out.println("✅ Code injected successfully");
            System.out.println("    Backup created: AILogic.java.backup");
            
            // Step 4: Compile
            System.out.println("\n[4/5] Compiling code...");
            if (!compileCode()) {
                System.err.println("❌ Compilation failed");
                System.err.println("    Restoring from backup...");
                injector.restoreFromBackup(DEFAULT_AILOGIC_PATH);
                return false;
            }
            System.out.println("✅ Code compiled successfully");
            
            // Step 5: Run tests
            System.out.println("\n[5/5] Running tests...");
            AILogic logic = new AILogic("test-bot");
            TestRunner runner = new TestRunner();
            TestResult result = runner.runAllTests(logic);
            
            if (result.isPassed()) {
                System.out.println("\n" + "=".repeat(60));
                System.out.println("✅ SUCCESS: Bot is ready!");
                System.out.println("=".repeat(60));
                System.out.println("Bot Name: " + spec.getBotName());
                System.out.println("Tests Passed: " + result.getPassedCount() + "/" + result.getTestCases().size());
                System.out.println("Execution Time: " + result.getExecutionTime() + "ms");
                System.out.println("\nYou can now run the game with: ./gradlew libertyRun");
                System.out.println("=".repeat(60) + "\n");
                return true;
            } else {
                System.err.println("\n" + "=".repeat(60));
                System.err.println("❌ FAILED: Tests did not pass");
                System.err.println("=".repeat(60));
                System.err.println(result.getDetailedReport());
                System.err.println("\nPlease review your bot-spec.md and try again.");
                System.err.println("=".repeat(60) + "\n");
                return false;
            }
            
        } catch (SpecParser.SpecParseException e) {
            System.err.println("\n❌ Specification parsing failed:");
            System.err.println("    " + e.getMessage());
            System.err.println("\nPlease check your bot-spec.md file.");
            return false;
            
        } catch (Exception e) {
            System.err.println("\n❌ Build failed:");
            System.err.println("    " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Validates the current bot without rebuilding
     * @return true if tests pass
     */
    public boolean validateBot() {
        System.out.println("\nValidating current bot implementation...");
        return ExecutionGate.allowExecution(true);
    }
    
    /**
     * Quick validation for fast feedback
     * @return true if basic tests pass
     */
    public boolean quickValidate() {
        System.out.println("\nRunning quick validation...");
        return ExecutionGate.quickValidation();
    }
    
    /**
     * Compiles the code
     * @return true if compilation succeeds
     */
    private boolean compileCode() {
        try {
            ProcessBuilder pb = new ProcessBuilder("./gradlew", "compileJava");
            pb.directory(new java.io.File("liberty-bikes-ai"));
            pb.redirectErrorStream(true);
            
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            return exitCode == 0;
            
        } catch (Exception e) {
            System.err.println("Compilation error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Counts lines in a string
     * @param text Text to count
     * @return Number of lines
     */
    private int countLines(String text) {
        return text.split("\n").length;
    }
    
    /**
     * Main method for standalone execution
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        BotBuilder builder = new BotBuilder();
        
        if (args.length > 0) {
            switch (args[0]) {
                case "build":
                    String specPath = args.length > 1 ? args[1] : DEFAULT_SPEC_PATH;
                    boolean success = builder.buildFromSpec(specPath);
                    System.exit(success ? 0 : 1);
                    break;
                    
                case "validate":
                    boolean valid = builder.validateBot();
                    System.exit(valid ? 0 : 1);
                    break;
                    
                case "quick":
                    boolean quickValid = builder.quickValidate();
                    System.exit(quickValid ? 0 : 1);
                    break;
                    
                default:
                    System.out.println("Usage: BotBuilder [build|validate|quick] [spec-path]");
                    System.exit(1);
            }
        } else {
            // Default: build from spec
            boolean success = builder.buildFromSpec();
            System.exit(success ? 0 : 1);
        }
    }
}

// Made with Bob
