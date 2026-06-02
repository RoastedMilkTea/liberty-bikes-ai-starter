# Complete Liberty Bikes AI Bot Development Workflow

This guide walks you through the complete process of creating, testing, and deploying an AI bot for Liberty Bikes using the spec-driven development approach.

## 📋 Table of Contents

1. [Overview](#overview)
2. [Prerequisites](#prerequisites)
3. [Step 1: Edit Bot Specification](#step-1-edit-bot-specification)
4. [Step 2: Generate Bot Code](#step-2-generate-bot-code)
5. [Step 3: Run Tests](#step-3-run-tests)
6. [Step 4: Iterate and Improve](#step-4-iterate-and-improve)
7. [Step 5: Deploy to Game](#step-5-deploy-to-game)
8. [Understanding Test Results](#understanding-test-results)
9. [Troubleshooting](#troubleshooting)

---

## Overview

The Liberty Bikes AI development workflow follows a **spec-driven approach**:

```
Bot Spec (Natural Language) → AI Code Generation → Automated Testing → Deployment
```

**Key Benefits:**
- ✅ No manual coding required
- ✅ Automated validation and testing
- ✅ Fast iteration cycles
- ✅ Clear separation of strategy and implementation

---

## Prerequisites

**Required:**
- Java 8 or higher
- Gradle (included via wrapper)
- Git

**Optional:**
- VS Code with Java extensions
- Bob AI assistant (for code generation)

**Project Structure:**
```
liberty-bikes-ai-starter/
├── liberty-bikes-ai/          # AI bot module
│   ├── bot-spec.md            # ← YOUR BOT SPECIFICATION
│   ├── src/main/java/...      # Generated code goes here
│   └── src/test/java/...      # Test framework
└── game-service/              # Main game (separate repo)
```

---

## Step 1: Edit Bot Specification

### 1.1 Open the Specification File

Navigate to: `liberty-bikes-ai/bot-spec.md`

### 1.2 Define Your Bot Strategy

The specification uses natural language to describe your bot's behavior:

```markdown
# Bot Specification

## Bot Identity
- **Name:** SpaceSeeker
- **Version:** 1.0.0
- **Author:** Your Name

## Strategy Overview
A balanced bot that looks ahead 20 spaces and prioritizes survival over aggression.

## Decision Making Logic

### Primary Goal
Maximize open space while avoiding obstacles and other players.

### Evaluation Criteria
For each possible direction (UP, DOWN, LEFT, RIGHT):
1. Count open spaces in a 20-space lookahead
2. Count nearby obstacles (within 5 spaces)
3. Check if direction continues current path

### Scoring Formula
```
score = (openSpaces * 0.6) - (obstacles * 0.3) + (continuity * 0.1)
```

### Decision Process
1. Evaluate all four directions
2. Select direction with highest score
3. If tie, prefer continuing current direction
4. If all blocked, choose least dangerous option
```

### 1.3 Key Specification Elements

**Required Sections:**
- **Bot Identity**: Name, version, author
- **Strategy Overview**: High-level approach
- **Decision Making Logic**: How the bot chooses moves
- **Evaluation Criteria**: What factors matter
- **Scoring Formula**: How to rank options

**Tips:**
- Be specific about lookahead distances
- Define clear priorities (survival vs aggression)
- Include edge case handling
- Specify tie-breaking rules

---

## Step 2: Generate Bot Code

### 2.1 Using Bob AI Assistant

**In VS Code with Bob:**

1. Open `bot-spec.md`
2. Ask Bob: 
   ```
   "Please read bot-spec.md and generate the AILogic.java implementation"
   ```
3. Bob will:
   - Parse your specification
   - Generate the `processAiMove()` method
   - Create helper methods
   - Inject code into `AILogic.java`

### 2.2 Manual Code Generation (Alternative)

If not using Bob, you can manually implement the logic in:
```
liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java
```

Focus on the `processAiMove()` method:
```java
public Direction processAiMove(GameTick gameTick) {
    // Your bot logic here
    return Direction.UP; // or DOWN, LEFT, RIGHT
}
```

---

## Step 3: Run Tests

### 3.1 Quick Test (Recommended)

Run the complete test suite with Gradle:

```bash
cd liberty-bikes-ai
./gradlew test
```

**Output:**
```
> Task :test

BUILD SUCCESSFUL in 500ms
```

### 3.2 View Test Results

**Console Output:**
- Shows test execution in real-time
- Displays pass/fail status
- Prints summary statistics

**HTML Report:**
```bash
open build/reports/tests/test/index.html
```

**Markdown Report:**
```bash
cat test-report.md
```

### 3.3 Alternative: Standalone Test Runner

```bash
cd liberty-bikes-ai
./run-tests.sh
```

This runs the same tests without Gradle overhead.

---

## Step 4: Iterate and Improve

### 4.1 Analyze Test Results

The test suite validates three areas:

**1. Compilation (Must Pass)**
- ✅ Code compiles without errors
- ✅ AILogic class instantiates correctly

**2. Behavior (Should Pass)**
- Direction variety (uses multiple directions)
- Obstacle avoidance (doesn't hit walls/trails)
- Boundary awareness (stays in bounds)
- Pattern detection (no stuck/straight-line behavior)

**3. Performance (Must Pass)**
- Execution time < 50ms per move
- Memory usage reasonable
- No exceptions/crashes

### 4.2 Common Issues and Fixes

#### Issue: "Only uses 1 direction"
**Cause:** Bot logic always returns same direction
**Fix:** Update scoring formula to differentiate directions

#### Issue: "Obstacle collision detected"
**Cause:** Bot doesn't check for obstacles properly
**Fix:** Improve `isSafeSpace()` or lookahead logic

#### Issue: "Straight-line behavior"
**Cause:** Bot doesn't adapt to environment
**Fix:** Add more sophisticated evaluation criteria

### 4.3 Iteration Cycle

```
1. Update bot-spec.md with improvements
2. Ask Bob to regenerate code
3. Run tests: ./gradlew test
4. Review test-report.md
5. Repeat until satisfied
```

**Typical Iteration Time:** 2-5 minutes per cycle

---

## Step 5: Deploy to Game

### 5.1 Build the AI Service

```bash
cd liberty-bikes-ai
./gradlew build
```

### 5.2 Start the AI Service

```bash
./gradlew libertyStart
```

The AI service will:
- Start on port 8083
- Register with the game service
- Wait for game invitations

### 5.3 Connect to Game Service

**If running locally:**
```bash
# In separate terminal
cd ../game-service
./gradlew libertyStart
```

**If using remote game:**
Update `src/main/resources/META-INF/microprofile-config.properties`:
```properties
game.service.url=https://your-game-server.com
```

### 5.4 Test in Real Game

1. Open game UI: http://localhost:3000
2. Start a new game
3. Your AI bot should join automatically
4. Watch it play!

---

## Understanding Test Results

### Test Report Format

```markdown
# Test Report: Complete Test Suite

**Status:** ✅ PASS / ❌ FAIL

**Tests:** 12/12 passed

**Execution Time:** 5ms

## Test Results

- ✅ **Compilation**: 1/1 tests passed
- ✅ **Behavior**: 5/5 tests passed
- ✅ **Performance**: 3/3 tests passed
```

### Interpreting Results

**✅ All Tests Pass (12/12)**
- Bot is ready for deployment
- Code is valid and performant
- Behavior is reasonable

**⚠️ Some Tests Fail (9-11/12)**
- Bot will work but may have issues
- Review failed tests and consider improvements
- Not blocking for deployment

**❌ Many Tests Fail (<9/12)**
- Bot has significant issues
- Review specification and regenerate
- Check for logic errors

### Test Categories Explained

#### 1. Compilation Tests
**Purpose:** Verify code is syntactically correct
**Critical:** Yes - bot won't run if this fails

#### 2. Behavioral Tests
**Purpose:** Detect problematic patterns
**Critical:** No - but indicates quality issues

**Sub-tests:**
- **Direction Variety**: Uses multiple directions (not stuck going one way)
- **Obstacle Avoidance**: Doesn't crash into walls/trails
- **Boundary Awareness**: Stays within game board
- **Straight-Line Detection**: Adapts to environment
- **Stuck Pattern Detection**: Doesn't repeat same moves

#### 3. Performance Tests
**Purpose:** Ensure bot responds quickly
**Critical:** Yes - slow bots get disqualified

**Sub-tests:**
- **Execution Time**: < 50ms per move (game requirement)
- **Memory Usage**: Reasonable heap usage
- **Stability**: No exceptions/crashes

---

## Troubleshooting

### Tests Won't Run

**Problem:** `./gradlew test` fails to compile

**Solutions:**
1. Check Java version: `java -version` (need 8+)
2. Clean build: `./gradlew clean build`
3. Check for syntax errors in AILogic.java

### Bot Fails All Behavioral Tests

**Problem:** Test report shows 0/5 behavioral tests passing

**Solutions:**
1. Check if `processAiMove()` is implemented
2. Verify method returns valid Direction
3. Ensure bot doesn't throw exceptions

### Bot Crashes in Real Game

**Problem:** Works in tests but crashes in actual game

**Solutions:**
1. Check logs: `liberty-bikes-ai/build/logs/`
2. Verify game service connection
3. Test with mock environment first

### Performance Issues

**Problem:** Bot times out (>50ms per move)

**Solutions:**
1. Reduce lookahead distance
2. Optimize scoring calculations
3. Remove expensive operations (file I/O, network calls)
4. Profile with: `./gradlew test --profile`

### Code Generation Issues

**Problem:** Bob generates invalid code

**Solutions:**
1. Simplify bot specification
2. Be more explicit about requirements
3. Check for conflicting instructions
4. Manually fix and test

---

## Quick Reference

### Essential Commands

```bash
# Run all tests
cd liberty-bikes-ai && ./gradlew test

# View test report
cat liberty-bikes-ai/test-report.md

# Build AI service
cd liberty-bikes-ai && ./gradlew build

# Start AI service
cd liberty-bikes-ai && ./gradlew libertyStart

# Stop AI service
cd liberty-bikes-ai && ./gradlew libertyStop

# Clean build
cd liberty-bikes-ai && ./gradlew clean build
```

### File Locations

| File | Purpose |
|------|---------|
| `liberty-bikes-ai/bot-spec.md` | Your bot specification |
| `liberty-bikes-ai/src/main/java/org/libertybikes/ai/AILogic.java` | Generated bot code |
| `liberty-bikes-ai/test-report.md` | Latest test results |
| `liberty-bikes-ai/build/reports/tests/test/index.html` | HTML test report |

### Test Result Codes

| Code | Meaning | Action |
|------|---------|--------|
| ✅ PASS | Test passed | Continue |
| ❌ FAIL | Test failed | Review and fix |
| ⚠️ WARN | Insufficient data | Run more ticks |
| 🔄 SKIP | Test skipped | Check prerequisites |

---

## Next Steps

1. **Create Your First Bot**
   - Edit `bot-spec.md` with a simple strategy
   - Generate code with Bob
   - Run tests and iterate

2. **Experiment with Strategies**
   - Try aggressive vs defensive approaches
   - Test different lookahead distances
   - Optimize scoring formulas

3. **Compete**
   - Deploy to game service
   - Watch your bot play
   - Refine based on performance

4. **Share**
   - Document your strategy
   - Share bot specifications
   - Learn from others

---

## Additional Resources

- **Main README**: `README-AI-STARTER.md`
- **Testing Guide**: `TESTING_WALKTHROUGH.md`
- **Architecture**: `SPEC_DRIVEN_ARCHITECTURE.md`
- **Bob Mode Config**: `bob-mode/ai-bot-builder.json`

---

**Happy Bot Building! 🤖🏍️**