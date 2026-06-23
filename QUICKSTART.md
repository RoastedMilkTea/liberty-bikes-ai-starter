# 🚀 Quick Start Guide - Liberty Bikes AI Bot Workshop

Get your bot running in 5 minutes!

## Step 1: Fork & Clone (2 min)

```bash
# Fork this repo on GitHub, then:
git clone https://github.com/YOUR_USERNAME/liberty-bikes-ai-starter.git
cd liberty-bikes-ai-starter/liberty-bikes-ai
```

## Step 2: Get Your Bot Key (1 min)

1. Open the game server: http://localhost:12000
2. Click **"Register Bot"**
3. Enter your bot name
4. **Copy the key** (looks like: `ABC1-DEF2-GHI3-JKL4`)

## Step 3: Configure (1 min)

```bash
nano src/main/resources/META-INF/microprofile-config.properties
```

Paste your key:
```properties
player_key=YOUR_KEY_HERE
GAME_SERVICE_URL/mp-rest/url=http://localhost:8080
```

Save: `Ctrl+X`, `Y`, `Enter`

## Step 4: Run Your Bot (1 min)

```bash
./gradlew libertyRun
```

**That's it!** Your bot is now playing! 🎮

---

## Next Steps: Improve Your Bot with Bob

### Make it Smarter

Tell Bob:
```
Bob, improve my bot to look 20 spaces ahead and prefer 
going straight when directions have equal space.
```

### Add Features

Tell Bob:
```
Bob, add trap detection - check if paths lead to dead ends 
and avoid them.
```

### Make it Aggressive

Tell Bob:
```
Bob, make my bot try to cut off other players by predicting 
their movement and blocking their path.
```

---

## Troubleshooting

**Bot won't connect?**
- Check game server is running
- Verify the URL is `http://localhost:8080`

**Build fails?**
- Make sure Java 8+ is installed: `java -version`

**Want to see logs?**
```bash
tail -f build/wlp/usr/servers/ai-service/logs/messages.log
```

---

## Workshop Challenge Ideas

1. **Survival Challenge**: Who can survive the longest?
2. **Efficiency Challenge**: Most wins with least code changes
3. **Creative Challenge**: Most unique bot strategy
4. **Team Challenge**: Build complementary bots that work together

**Have fun building!** 🏍️💨