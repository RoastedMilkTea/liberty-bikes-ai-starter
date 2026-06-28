#!/bin/bash
# Liberty Bikes AI Test Runner
# Runs comprehensive tests on the AI bot implementation

echo "Liberty Bikes AI - Test Suite Runner"
echo "===================================="
echo ""

# Navigate to project directory
cd "$(dirname "$0")"

# Compile the code
echo "Step 1: Compiling code..."
./gradlew compileJava
if [ $? -ne 0 ]; then
    echo "❌ Compilation failed!"
    exit 1
fi
echo "✅ Compilation successful"
echo ""

# Run tests
echo "Step 2: Running test suite..."
java -cp "build/classes/java/test:build/classes/java/main:$(find ~/.gradle/caches -name '*.jar' 2>/dev/null | grep -E '(jakarta|microprofile|javaparser)' | head -20 | tr '\n' ':')" org.libertybikes.ai.test.TestRunner

# Check exit code
if [ $? -eq 0 ]; then
    echo ""
    echo "✅ All tests passed!"
    exit 0
else
    echo ""
    echo "❌ Some tests failed. Check test-report.md for details."
    exit 1
fi

# Made with Bob
