import org.libertybikes.ai.AILogic;
import org.libertybikes.ai.AILogic.DIRECTION;
import org.libertybikes.ai.model.GameTick;
import org.libertybikes.ai.model.Player;
import java.util.ArrayList;

public class SimpleTest {
    public static void main(String[] args) {
        AILogic bot = new AILogic("test-bot");
        
        // Create a simple game tick
        GameTick tick = new GameTick();
        tick.obstacles = new ArrayList<>();
        tick.movingObstacles = new ArrayList<>();
        tick.players = new ArrayList<>();
        
        // Add the bot as a player at position (60, 60)
        Player p = new Player();
        p.id = "test-bot";
        p.x = 59;  // top-left of 3x3
        p.y = 59;
        p.width = 3;
        p.height = 3;
        p.direction = DIRECTION.RIGHT;
        tick.players.add(p);
        
        System.out.println("Testing bot decision-making in empty board:");
        System.out.println("Bot starts at center (60, 60) going RIGHT\n");
        
        for (int i = 0; i < 10; i++) {
            DIRECTION decision = bot.processAiMove(tick);
            System.out.println("Tick " + (i+1) + ": Bot chose " + decision);
            
            // Update player position for next tick
            switch (decision) {
                case UP: p.y--; break;
                case DOWN: p.y++; break;
                case LEFT: p.x--; break;
                case RIGHT: p.x++; break;
            }
            p.direction = decision;
        }
    }
}
