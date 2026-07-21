# Liberty Bikes AI Bot Starter 🏍️🤖

Build your own AI bot for Liberty Bikes using spec-driven development with Bob!

## What is This?

This is a starter project for creating a custom AI bot that plays Liberty Bikes — a real-time multiplayer arena game where your bike leaves a permanent trail and the last bike alive wins. You'll use **spec-driven development** with Bob (your AI coding assistant) to describe your bot's behaviour in plain English, and Bob will generate the Java code for you.

---

## Prerequisites

- Java 8 or 11 with `JAVA_HOME` set
- Git
- A running Liberty Bikes game server (see [Starting the Game Server](#starting-the-game-server) below)
- Bob AI assistant open in your IDE

---

## Starting the Game Server

The AI bot connects to a separate Liberty Bikes game server. The game server is **not** bundled in this repository — it lives in the [OpenLiberty/liberty-bikes](https://github.com/OpenLiberty/liberty-bikes) repo.

### Option A — Run the game server locally

```bash
git clone git@github.com:OpenLiberty/liberty-bikes.git
cd liberty-bikes
./gradlew start
```

Once all services are up, the game UI is available at **http://localhost:12000**.  
The game service (which your bot connects to) runs at **http://localhost:8080**.

To stop it later:
```bash
./gradlew stop
```

### Option B — Connect to a hosted game server

Your lab or workshop administrator will give you a server URL. Skip the local setup and go straight to [Registering Your Bot](#registering-your-bot), substituting the admin's URL wherever `http://localhost:8080` or `http://localhost:12000` appear.

---

## Registering Your Bot

1. Open the game UI (e.g. **http://localhost:12000**) in a browser.
2. Click **"Register Bot"**.
3. Enter a name for your bot, then click **"Register Bot"** again.
4. **Copy the player key** that is generated (it looks like `XXXX-XXXX-XXXX-XXXX`).

---

## Configuring Your Bot

Open `liberty-bikes-ai/src/main/resources/META-INF/microprofile-config.properties` and paste in your key:

```properties
player_key=YOUR_PLAYER_KEY_HERE

# Update this if connecting to a remote game server
GAME_SERVICE_URL/mp-rest/url=http://localhost:8080
```

---

## Starting Your Bot

From the `liberty-bikes-ai/` directory:

```bash
./gradlew libertyRun
```

Your bot will start, register with the game server, and queue up for the next round automatically. Watch its progress in:

```
liberty-bikes-ai/build/wlp/usr/servers/ai-service/logs/messages.log
```

To stop the bot:

```bash
./gradlew stop
```

---

## Building Your Bot's Logic — Using Bob

The bot ships with a placeholder `processAiMove()` method that just drives straight. To make it actually play, you use Bob to generate real strategy code. **For a full step-by-step walkthrough, see [README-AI-STARTER.md](README-AI-STARTER.md).**

Here's the short version:

1. **Fill in `liberty-bikes-ai/bot-spec.md`** — describe what you want your bot to do in plain English.
2. **Ask Bob to generate the code** — Bob reads the spec and supporting files and injects working Java into `AILogic.java`.
3. **Run `./gradlew libertyRun`** — watch your bot play live.
4. **Iterate** — give Bob feedback and refine the spec until you're happy.

---

## Project Layout

```
liberty-bikes-ai/               ← the only module you need to touch
├── bot-spec.md                 ← describe your strategy here
├── docs/
│   ├── game-constitution.md    ← fixed game rules (read-only reference)
│   └── data-model-reference.md ← Java data model reference
├── src/main/java/org/libertybikes/ai/
│   ├── AILogic.java            ← ⭐ your bot's brain — Bob edits this
│   ├── model/                  ← GameTick, Player, Obstacle POJOs
│   ├── restclient/             ← REST client for game-service
│   └── service/                ← WebSocket, registration, config
└── src/main/resources/
    └── META-INF/
        └── microprofile-config.properties  ← player key + server URL
```

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Bot won't connect | Verify game server is running and `GAME_SERVICE_URL` is correct |
| `player_key` error on startup | Ensure the key is pasted into `microprofile-config.properties` |
| Build fails | Confirm `java -version` shows Java 8 or 11; run `./gradlew clean libertyRun` |
| Bot crashes immediately | Check `messages.log`; confirm `AILogic.java` compiles without errors |
| Hot reload not working | Run `./gradlew war` to force a rebuild, or `./gradlew libertyStop libertyRun` |
