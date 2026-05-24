import java.awt.Color;

/**
 * Represents a player in the Snakes and Ladders game
 */
public class Player {
    private String name;
    private int position;
    private Color color;
    private int playerNumber;

    public Player(int playerNumber, Color color) {
        this.playerNumber = playerNumber;
        this.name = "Player " + playerNumber;
        this.position = 0; // Start at position 0 (off the board)
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public Color getColor() {
        return color;
    }

    public int getPlayerNumber() {
        return playerNumber;
    }

    public void reset() {
        this.position = 0;
    }
}
