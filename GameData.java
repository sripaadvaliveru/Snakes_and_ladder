import java.util.HashMap;
import java.util.Map;

/**
 * Contains the game data including snake and ladder positions
 */
public class GameData {
    private Map<Integer, Integer> snakes;
    private Map<Integer, Integer> ladders;

    public GameData() {
        initializeSnakes();
        initializeLadders();
    }

    private void initializeSnakes() {
        snakes = new HashMap<>();
        // Standard snake positions (head -> tail)
        snakes.put(99, 78);
        snakes.put(95, 75);
        snakes.put(93, 73);
        snakes.put(87, 36);
        snakes.put(64, 60);
        snakes.put(62, 19);
        snakes.put(54, 34);
        snakes.put(17, 7);
    }

    private void initializeLadders() {
        ladders = new HashMap<>();
        // Standard ladder positions (bottom -> top)
        ladders.put(4, 14);
        ladders.put(9, 31);
        ladders.put(21, 42);
        ladders.put(28, 84);
        ladders.put(36, 44);
        ladders.put(51, 67);
        ladders.put(71, 91);
        ladders.put(80, 100);
    }

    public Map<Integer, Integer> getSnakes() {
        return snakes;
    }

    public Map<Integer, Integer> getLadders() {
        return ladders;
    }

    public boolean hasSnake(int position) {
        return snakes.containsKey(position);
    }

    public boolean hasLadder(int position) {
        return ladders.containsKey(position);
    }

    public int getSnakeEnd(int position) {
        return snakes.getOrDefault(position, position);
    }

    public int getLadderEnd(int position) {
        return ladders.getOrDefault(position, position);
    }
}
