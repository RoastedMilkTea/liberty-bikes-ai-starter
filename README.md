# Liberty Bikes AI Bot Starter 🏍️🤖

Build your own AI bot for Liberty Bikes using spec-driven development!

## 🎯 What is This?

This is a starter project for creating custom AI bots that play Liberty Bikes. You'll use **spec-driven development** with Bob (AI coding assistant) to describe your bot's behavior in plain English, and Bob will generate the code for you!

## 🚀 Quick Start

### Prerequisites

- Java 8 or newer ([Download here](https://adoptopenjdk.net/))
- Git
- A Liberty Bikes game server to connect to
- Bob AI assistant (in your IDE)

### Step 1: Fork This Repository

Click the "Fork" button at the top right of this page to create your own copy.

### Step 2: Clone Your Fork

```bash
git clone https://github.com/YOUR_USERNAME/liberty-bikes-ai-starter.git
cd liberty-bikes-ai-starter/liberty-bikes-ai
```

### Step 3: Get Your Bot Key

1. Go to your Liberty Bikes game server (e.g., `http://localhost:12000`)
2. Click "Register Bot"
3. Enter a name for your bot
4. Copy the player key that's generated

### Step 4: Configure Your Bot

Edit `src/main/resources/META-INF/microprofile-config.properties`:

```properties
player_key=YOUR_BOT_KEY_HERE
GAME_SERVICE_URL/mp-rest/url=http://localhost:8080
```

### Step 5: Build and Run Your Bot

```bash
./gradlew libertyRun
```

Your bot will connect to the game and start playing!

## 🎨 Spec-Driven Development with Bob

Instead of writing code manually, you describe what you want your bot to do, and Bob generates the code!

### Example: Create a Simple Bot

Open Bob in your IDE and say:

```
Bob, I want to create a bot that:
- Looks 10 spaces ahead in all three directions (forward, left, right)
- Chooses the direction with the most open space
- Avoids walls and obstacles
- Updates the AILogic.java file
```

Bob will generate the code and update `src/main/java/org/libertybikes/ai/AILogic.java`!

### Example: Improve Your Bot

```
Bob, improve my bot to:
- Look 20 spaces ahead instead of 10
- Prefer going straight when multiple directions have equal space
- Turn earlier when approaching obstacles (within 5 spaces)
```

### Example: Add Advanced Features

```
Bob, add these features to my bot:
- Detect dead-end traps by checking if paths lead to enclosed spaces
- Avoid other players by giving them a 3-space buffer
- Implement emergency evasion when all paths are blocked
```

## 📁 Project Structure

```
liberty-bikes-ai/
├── src/main/java/org/libertybikes/ai/
│   ├── AILogic.java              # Your bot's brain - edit this!
│   ├── model/                    # Game state models
│   ├── service/                  # Connection to game server
│   └── test/                     # Testing framework
├── src/main/resources/
│   └── META-INF/
│       └── microprofile-config.properties  # Configuration
├── bot-spec.md                   # Bot specification template
├── build.gradle                  # Build configuration
└── README.md                     # This file
```

## 🧪 Testing Your Bot

Run the test suite:

```bash
./gradlew test
```

Or use the test script:

```bash
./run-tests.sh
```

## 📖 Bot Specification

See `bot-spec.md` for a template to describe your bot's behavior. This helps Bob understand what you want to build!

## 🎮 Game Mechanics

### Board
- 120x120 grid
- Top-left is [0][0]
- Your bot is 3x3 pixels

### Obstacles
- Fixed obstacles (walls, map features)
- Moving obstacles
- Player trails (including your own!)
- Other players

### Objective
Survive longer than other players by avoiding collisions!

## 🔧 Advanced Configuration

### Running Multiple Bots

To run multiple bots from the same code:

1. Copy the `liberty-bikes-ai` folder:
   ```bash
   cp -r liberty-bikes-ai liberty-bikes-ai-bot2
   ```

2. Configure bot 2 with a different player key

3. Run on different ports:
   ```bash
   # Bot 1
   cd liberty-bikes-ai
   ./gradlew libertyRun

   # Bot 2 (in another terminal)
   cd liberty-bikes-ai-bot2
   ./gradlew libertyRun -PhttpPort=8084 -PhttpsPort=8276
   ```

### Connecting to Remote Game Server

Update `microprofile-config.properties`:

```properties
GAME_SERVICE_URL/mp-rest/url=http://your-server.com:8080
```

## 📚 Documentation

- `SPEC_DRIVEN_WORKFLOW.md` - Detailed guide on spec-driven development
- `SPEC_EXAMPLES.md` - Example bot specifications
- `TESTING_WALKTHROUGH.md` - How to test your bot
- `bot-spec.md` - Template for describing your bot

## 🤝 Contributing

1. Fork this repository
2. Create your bot
3. Share your bot specification in the discussions!

## 📝 License

See [LICENSE](LICENSE) file for details.

## 🎓 Workshop Guide

This starter is perfect for workshops! Here's a suggested flow:

1. **Setup (10 min)**: Fork, clone, configure
2. **First Bot (20 min)**: Use Bob to create a simple space-maximizing bot
3. **Improvements (30 min)**: Add features like obstacle avoidance, trap detection
4. **Competition (30 min)**: Run bots against each other!
5. **Showcase (20 min)**: Share strategies and code

## 🆘 Troubleshooting

### Bot won't connect
- Check that game server is running
- Verify `GAME_SERVICE_URL` is correct
- Ensure player_key is valid

### Build fails
- Make sure Java 8+ is installed
- Run `./gradlew clean build`

### Bot crashes immediately
- Check logs in `build/wlp/usr/servers/ai-service/logs/messages.log`
- Verify AILogic.java compiles without errors

## 🌟 Example Bots

Check out these bot strategies:

- **Space Maximizer**: Always goes where there's the most room
- **Wall Hugger**: Follows walls to create enclosed spaces
- **Aggressive**: Tries to trap other players
- **Defensive**: Focuses on survival over aggression

Create your own strategy and share it!

---

**Ready to build your bot? Start with `./gradlew libertyRun` and let Bob help you code!** 🚀
