# Liberty Bikes AI - New Spec-Driven Workflow Guide

## Overview

The new workflow transforms how you create AI bots for Liberty Bikes. Instead of writing Java code directly, you describe your bot's behavior in natural language, and the system automatically generates, tests, and validates the implementation.

---

## 🎯 The Complete Workflow

### Step 1: Edit Your Bot Specification

**File:** [`liberty-bikes-ai/bot-spec.md`](liberty-bikes-ai/bot-spec.md)

This is where you describe your bot's behavior in plain English. The file is already populated with a working example bot called "SpaceSeeker" that you can modify or use as a template.

**Key sections to edit:**

```markdown
## Bot Identity
- **Name:** YourBotName
- **Strategy Type:** Defensive | Aggressive | Balanced | Custom

## Core Behavior
### Decision Making Strategy
Describe in detail how your bot should make decisions.
Example: "Look ahead 15 spaces in all directions and choose 
the path with the most open space..."

## Look-Ahead Configuration
- **Look-Ahead Distance:** 15 spaces (how far to scan)
- **Directions to Evaluate:** All four (UP, DOWN, LEFT, RIGHT)

## Risk Assessment
- **Level:** Low | Medium | High
- **Minimum Safe Distance:** 8 spaces
```

**Pro Tips:**
- Be specific with numbers (e.g., "look 15 spaces ahead" not "look ahead a bit")
- Describe edge cases (e.g., "When all paths blocked, choose least bad option")
- Include test scenarios to verify expected behavior

---

### Step 2: Ask Bob to Generate Code

Once you've edited your specification, ask Bob to read it and generate the Java implementation:

**Command:**
```
"Bob, read my bot-spec.md and generate the AI code"
```

**What Bob will do:**
1. ✅ Read and parse [`bot-spec.md`](liberty-bikes-ai/bot-spec.md)
2. ✅ Validate your specification (check for required sections, valid parameters)
3. ✅ Generate Java code based on your description
4. ✅ Inject the code into [`AILogic.java`](liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java)
5. ✅ Automatically run comprehensive tests
6. ✅ Provide a detailed test report

**Behind the scenes:**
- Bob uses the [`SpecParser`](liberty-bikes-ai/src/main/java/org/libertybikes/ai/parser/SpecParser.java) to read your spec
- The [`CodeGenerator`](liberty-bikes-ai/src/main/java/org/libertybikes/ai/generator/CodeGenerator.java) creates Java code
- The [`CodeInjector`](liberty-bikes-ai/src/main/java/org/libertybikes/ai/injector/CodeInjector.java) merges it into AILogic.java
- No manual code editing required!

---

### Step 3: Automatic Testing & Validation

Bob automatically runs a comprehensive test suite to ensure your bot works correctly:

#### Test Suite Components

**1. Compilation Tests** ([`CompilationTest.java`](liberty-bikes-ai/src/test/java/org/libertybikes/ai/test/CompilationTest.java))
- ✅ Code compiles without errors
- ✅ No syntax issues
- ✅ All imports resolved

**2. Behavioral Tests** ([`BehaviorTest.java`](liberty-bikes-ai/src/test/java/org/libertybikes/ai/test/BehaviorTest.java))
- ✅ **Straight-Line Detection:** Ensures bot changes direction (fails if >95% same direction)
- ✅ **Stuck Detection:** Identifies oscillating patterns (fails if >30% back-and-forth)
- ✅ **Boundary Awareness:** Verifies bot respects board edges
- ✅ **Obstacle Avoidance:** Tests collision detection
- ✅ **Direction Variety:** Ensures bot uses multiple directions

**3. Performance Tests** ([`PerformanceTest.java`](liberty-bikes-ai/src/test/java/org/libertybikes/ai/test/PerformanceTest.java))
- ✅ **Execution Time:** Must complete decisions in <50ms per tick
- ✅ **Memory Usage:** Monitors resource consumption
- ✅ **Stability:** Checks for crashes or hangs

**4. Mock Game Environment** ([`MockGameEnvironment.java`](liberty-bikes-ai/src/test/java/org/libertybikes/ai/test/MockGameEnvironment.java))
- Simulates game without full server
- Tests scenarios: corner start, open field, narrow corridor, surrounded
- Runs 100 game ticks to analyze behavior

#### Test Orchestration

The [`TestRunner`](liberty-bikes-ai/src/test/java/org/libertybikes/ai/test/TestRunner.java) coordinates all tests:

```
[1/3] Running Compilation Tests...
[2/3] Running Behavioral Tests...
[3/3] Running Performance Tests...
```

---

### Step 4: Review Test Results

Bob will provide a detailed test report showing:

#### ✅ Passing Report Example:

```markdown
# Bot Test Report: YourBotName

**Overall Status:** ✅ PASS

## Compilation
✅ Code compiles successfully

## Behavioral Tests
✅ Direction changes: 18 changes in 100 ticks
✅ No straight-line behavior detected
✅ No stuck patterns detected
✅ Boundary awareness confirmed
✅ Obstacle avoidance working
✅ Direction variety: 4/4 directions used

## Performance Tests
✅ Average execution time: 2.1ms
✅ Max execution time: 3.8ms (well under 50ms limit)

## Recommendation
✅ **Bot is ready for game execution**
```

#### ❌ Failing Report Example:

```markdown
# Bot Test Report: BrokenBot

**Overall Status:** ❌ FAIL

## Behavioral Tests
❌ FAIL: Straight-line behavior detected
   - Bot went RIGHT for 97/100 ticks
   - Only changed direction 3 times
   - Appears to ignore obstacles

## Issues Detected
**Problem:** Bot rarely changes direction
**Impact:** Will crash into obstacles quickly
**Suggestion:** Review decision-making logic in spec
  - Ensure all directions are evaluated
  - Check that best direction is actually selected
  - Verify obstacle detection is working

## Recommendation
❌ **Bot is NOT ready for game execution**
```

---

### Step 5: Execution Gate

The [`ExecutionGate`](liberty-bikes-ai/src/main/java/org/libertybikes/ai/gate/ExecutionGate.java) acts as a quality control checkpoint:

**Pass Criteria (Bot can run):**
- ✅ Code compiles successfully
- ✅ All behavioral tests pass
- ✅ Performance is within limits
- ✅ No critical issues detected

**Fail Criteria (Bot is blocked):**
- ❌ Compilation errors
- ❌ Straight-line behavior
- ❌ Stuck patterns
- ❌ Boundary violations
- ❌ Performance issues

**If tests fail:**
1. Review the detailed feedback
2. Update your [`bot-spec.md`](liberty-bikes-ai/bot-spec.md) based on suggestions
3. Ask Bob to regenerate the code
4. Tests run automatically again

---

### Step 6: Run Your Bot in the Game

Once tests pass, you can run your bot:

#### Option A: Run Locally (Development)

**Start core services:**
```bash
# From liberty-bikes-ai-starter root
./gradlew start
```

**Register your bot:**
1. Open http://localhost:12000
2. Click "Register Bot"
3. Enter a bot name
4. Copy the generated Bot ID

**Configure bot ID:**
Edit [`liberty-bikes-ai/src/main/resources/META-INF/microprofile-config.properties`](liberty-bikes-ai/src/main/resources/META-INF/microprofile-config.properties):
```properties
player_key=YOUR_BOT_ID_HERE
```

**Start AI service:**
```bash
cd liberty-bikes-ai
./gradlew start
```

**Watch your bot play:**
1. Go to http://localhost:12000
2. Click "Host Round"
3. Your bot automatically joins and plays!

#### Option B: Connect to Remote Server (Competition)

**Stop local services:**
```bash
./gradlew stop
```

**Configure remote connection:**
Edit [`microprofile-config.properties`](liberty-bikes-ai/src/main/resources/META-INF/microprofile-config.properties):
```properties
# Register bot at http://ADMIN_IP:12000 first
player_key=YOUR_NEW_BOT_ID

# Uncomment and update with admin's IP
GAME_SERVICE_URL/mp-rest/url=http://ADMIN_IP:8080
```

**Start your bot:**
```bash
cd liberty-bikes-ai
./gradlew start
```

---

## 🔄 Iteration & Refinement

### Common Issues & Solutions

#### Issue: Bot Goes Straight

**Symptoms:**
- Rarely changes direction
- Crashes into obstacles
- Test shows >90% same direction

**Solution:**
Update your spec's decision-making strategy:
```markdown
## Core Behavior
### Decision Making Strategy
❌ Before: "Go forward unless blocked"
✅ After: "Evaluate all 4 directions each tick, 
          score each based on open space, 
          choose highest score"
```

#### Issue: Bot Gets Stuck

**Symptoms:**
- Oscillates between two directions
- Back-and-forth movement
- High oscillation rate in tests

**Solution:**
Add direction continuity to your spec:
```markdown
## Look-Ahead Configuration
### Evaluation Criteria
Add: "Tertiary Factor (10% weight): Direction continuity
      - Slight preference for maintaining current direction"
```

#### Issue: Bot Too Cautious/Aggressive

**Solution:**
Adjust risk tolerance in your spec:
```markdown
## Risk Assessment
### Risk Tolerance
- **Level:** Medium (adjust to Low/High)
- **Minimum Safe Distance:** 8 spaces (adjust 3-20)
```

---

## 🧪 Manual Testing (Optional)

If you want to run tests manually without Bob:

### Run All Tests
```bash
cd liberty-bikes-ai
./gradlew test
```

### Run Specific Test
```bash
# Run just compilation test
./gradlew test --tests CompilationTest

# Run just behavioral tests
./gradlew test --tests BehaviorTest
```

### Generate Test Report
```bash
cd liberty-bikes-ai/src/test/java/org/libertybikes/ai/test
javac -cp .:../../../main/java TestRunner.java
java TestRunner
# Creates test-report.md
```

### Check Execution Gate
The execution gate runs automatically when the AI service starts, but you can test it manually:

```java
// In your code
boolean canRun = ExecutionGate.allowExecution(true);
if (!canRun) {
    System.err.println("Bot failed validation!");
}
```

---

## 📊 Understanding Test Output

### Test Files Location
```
liberty-bikes-ai/src/test/java/org/libertybikes/ai/test/
├── TestRunner.java          # Orchestrates all tests
├── CompilationTest.java     # Validates code compiles
├── BehaviorTest.java        # Detects problematic patterns
├── PerformanceTest.java     # Checks execution speed
├── MockGameEnvironment.java # Simulates game
├── TestCase.java            # Individual test result
└── TestResult.java          # Combined test results
```

### Reading Test Logs

When tests run, you'll see output like:
```
============================================================
Running Liberty Bikes AI Test Suite
============================================================

[1/3] Running Compilation Tests...
✅ Compilation passed

[2/3] Running Behavioral Tests...
✅ Behavioral tests passed

[3/3] Running Performance Tests...
✅ Performance tests passed

============================================================
Test Summary
============================================================
Overall Status: ✅ PASS
Tests Passed: 8/8
Execution Time: 1234ms
============================================================
```

---

## 🎓 Best Practices

### 1. Start Simple
- Begin with basic behavior
- Test and iterate
- Add complexity gradually

### 2. Be Explicit in Your Spec
- Use specific numbers (e.g., "15 spaces" not "some distance")
- Describe edge cases
- Define success criteria

### 3. Test Frequently
- Test after each spec change
- Don't wait until "done"
- Catch issues early

### 4. Read Reports Thoroughly
- Understand what failed
- Follow suggestions
- Look for patterns

### 5. Use Version Control
- Commit working specs
- Track changes over time
- Easy to revert if needed

---

## 🚀 Quick Reference

### Essential Files
- **Your Spec:** [`liberty-bikes-ai/bot-spec.md`](liberty-bikes-ai/bot-spec.md)
- **Generated Code:** [`liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java`](liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java)
- **Config:** [`liberty-bikes-ai/src/main/resources/META-INF/microprofile-config.properties`](liberty-bikes-ai/src/main/resources/META-INF/microprofile-config.properties)

### Essential Commands
```bash
# Start core services
./gradlew start

# Start AI service
cd liberty-bikes-ai && ./gradlew start

# Stop services
./gradlew stop

# Run tests manually
cd liberty-bikes-ai && ./gradlew test

# Open game UI
open http://localhost:12000
```

### Ask Bob For Help
- "Bob, read my bot-spec.md and generate the AI code"
- "Bob, why did my bot fail the straight-line test?"
- "Bob, how can I make my bot more aggressive?"
- "Bob, explain the path scoring algorithm"

---

## 📚 Additional Resources

- **[Workflow Guide](SPEC_DRIVEN_WORKFLOW.md)** - Comprehensive user guide
- **[Architecture](SPEC_DRIVEN_ARCHITECTURE.md)** - Technical design details
- **[Testing Walkthrough](TESTING_WALKTHROUGH.md)** - Manual testing guide
- **[System Summary](SPEC_DRIVEN_SYSTEM_SUMMARY.md)** - Implementation status

---

## 🎯 Summary

**The New Workflow:**
1. ✏️ Edit [`bot-spec.md`](liberty-bikes-ai/bot-spec.md) - Describe your bot in natural language
2. 🤖 Ask Bob - "Read my bot-spec.md and generate the AI code"
3. ✅ Automatic Testing - Comprehensive validation runs automatically
4. 📊 Review Results - Get detailed feedback on what works/fails
5. 🔄 Iterate - Refine spec based on feedback, regenerate
6. 🎮 Play - Once tests pass, watch your bot compete!

**Key Benefits:**
- ✨ No Java coding required
- 🛡️ Automatic quality assurance
- ⚡ Fast iteration cycles
- 📖 Clear, actionable feedback
- 🎓 Learn from generated code

**Remember:** The system is designed to help you create better bots faster. Focus on strategy and behavior, let the system handle implementation and validation!

---

**Happy Bot Building! 🤖🚴**