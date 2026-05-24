import java.awt.*;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Map;

/**
 * Custom panel to draw the game board with snakes and ladders
 */
public class Board extends Canvas {
    private static final int CELL_SIZE = 50;
    private static final int BOARD_SIZE = 10;
    private static final int TOKEN_SIZE = 20;

    private GameData gameData;
    private List<Player> players;

    public Board(GameData gameData, List<Player> players) {
        this.gameData = gameData;
        this.players = players;
        setPreferredSize(new Dimension(CELL_SIZE * BOARD_SIZE + 50, CELL_SIZE * BOARD_SIZE + 50));
        setBackground(new Color(255, 248, 220));
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBoard(g2d);
        drawSnakesAndLadders(g2d);
        drawPlayers(g2d);
    }

    private void drawBoard(Graphics2D g) {
        // Draw cells
        int number = 100;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int x = (row % 2 == 0) ? col * CELL_SIZE + 25 : (BOARD_SIZE - 1 - col) * CELL_SIZE + 25;
                int y = row * CELL_SIZE + 25;

                // Alternate cell colors
                if ((row + col) % 2 == 0) {
                    g.setColor(new Color(240, 240, 240));
                } else {
                    g.setColor(new Color(220, 220, 220));
                }
                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);

                // Draw cell border
                g.setColor(Color.GRAY);
                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);

                // Draw number
                g.setColor(Color.BLACK);
                g.setFont(new Font("Arial", Font.BOLD, 12));
                String numStr = String.valueOf(number);
                FontMetrics fm = g.getFontMetrics();
                int textX = x + 5;
                int textY = y + 15;
                g.drawString(numStr, textX, textY);

                number--;
            }
        }

        // Draw start position (0) below the board
        g.setColor(new Color(144, 238, 144));
        g.fillRect(25, BOARD_SIZE * CELL_SIZE + 25, CELL_SIZE, CELL_SIZE);
        g.setColor(Color.BLACK);
        g.drawRect(25, BOARD_SIZE * CELL_SIZE + 25, CELL_SIZE, CELL_SIZE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("START", 30, BOARD_SIZE * CELL_SIZE + 45);
    }

    private void drawSnakesAndLadders(Graphics2D g) {
        // Draw ladders (in blue)
        g.setStroke(new BasicStroke(4));
        Map<Integer, Integer> ladders = gameData.getLadders();
        for (Map.Entry<Integer, Integer> ladder : ladders.entrySet()) {
            Point start = getPositionCoordinates(ladder.getKey());
            Point end = getPositionCoordinates(ladder.getValue());

            // Draw ladder with two parallel lines
            g.setColor(new Color(0, 150, 255));
            g.drawLine(start.x - 5, start.y, end.x - 5, end.y);
            g.drawLine(start.x + 5, start.y, end.x + 5, end.y);

            // Draw rungs
            int steps = 3;
            for (int i = 0; i <= steps; i++) {
                int x1 = start.x - 5 + ((end.x - 5 - start.x + 5) * i / steps);
                int y1 = start.y + ((end.y - start.y) * i / steps);
                int x2 = start.x + 5 + ((end.x + 5 - start.x - 5) * i / steps);
                int y2 = start.y + ((end.y - start.y) * i / steps);
                g.drawLine(x1, y1, x2, y2);
            }
        }

        // Draw snakes (in red/green)
        Map<Integer, Integer> snakes = gameData.getSnakes();
        for (Map.Entry<Integer, Integer> snake : snakes.entrySet()) {
            Point head = getPositionCoordinates(snake.getKey());
            Point tail = getPositionCoordinates(snake.getValue());

            // Draw snake body with curve
            g.setColor(new Color(34, 139, 34));
            g.setStroke(new BasicStroke(5));

            // Calculate control points for a smooth curve
            int ctrlX1 = (head.x + tail.x) / 2 + 30;
            int ctrlY1 = (head.y + tail.y) / 2 - 30;
            int ctrlX2 = (head.x + tail.x) / 2 - 30;
            int ctrlY2 = (head.y + tail.y) / 2 + 30;

            // Draw cubic curve for snake body
            Path2D path = new Path2D.Double();
            path.moveTo(head.x, head.y);
            path.curveTo(ctrlX1, ctrlY1, ctrlX2, ctrlY2, tail.x, tail.y);
            g.draw(path);

            // Draw snake head
            g.setColor(Color.RED);
            g.fillOval(head.x - 8, head.y - 8, 16, 16);
            g.setColor(Color.BLACK);
            g.fillOval(head.x - 2, head.y - 2, 4, 4);

            // Draw snake tail
            g.setColor(new Color(34, 139, 34));
            g.fillOval(tail.x - 6, tail.y - 6, 12, 12);
        }

        g.setStroke(new BasicStroke(1));
    }

    private void drawPlayers(Graphics2D g) {
        // Count how many players are on each position
        int[] playerCounts = new int[101];
        for (Player player : players) {
            playerCounts[player.getPosition()]++;
        }

        // Track how many players we've drawn at each position
        int[] drawnCounts = new int[101];

        for (Player player : players) {
            int position = player.getPosition();
            Point coords = getPositionCoordinates(position);

            // Calculate offset based on how many players are at this position
            int totalAtPos = playerCounts[position];
            int indexAtPos = drawnCounts[position];

            int offsetX = 0;
            int offsetY = 0;

            if (totalAtPos == 1) {
                // Single player - center
                offsetX = 0;
                offsetY = 0;
            } else if (totalAtPos == 2) {
                // Two players - side by side
                offsetX = (indexAtPos == 0) ? -12 : 12;
            } else if (totalAtPos == 3) {
                // Three players - triangle formation
                offsetX = (indexAtPos == 0) ? 0 : ((indexAtPos == 1) ? -12 : 12);
                offsetY = (indexAtPos == 0) ? -12 : 6;
            } else {
                // Four players - square formation
                offsetX = (indexAtPos % 2 == 0) ? -12 : 12;
                offsetY = (indexAtPos < 2) ? -12 : 6;
            }

            // Draw player token
            g.setColor(player.getColor());
            g.fillOval(coords.x - TOKEN_SIZE / 2 + offsetX,
                    coords.y - TOKEN_SIZE / 2 + offsetY,
                    TOKEN_SIZE, TOKEN_SIZE);

            // Draw border
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(2));
            g.drawOval(coords.x - TOKEN_SIZE / 2 + offsetX,
                    coords.y - TOKEN_SIZE / 2 + offsetY,
                    TOKEN_SIZE, TOKEN_SIZE);

            // Draw player number on token
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            String playerNum = String.valueOf(player.getPlayerNumber());
            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(playerNum);
            int textHeight = fm.getAscent();
            g.drawString(playerNum,
                    coords.x - textWidth / 2 + offsetX,
                    coords.y + textHeight / 2 - 2 + offsetY);

            g.setStroke(new BasicStroke(1));

            drawnCounts[position]++;
        }
    }

    private Point getPositionCoordinates(int position) {
        if (position == 0) {
            // Start position below the board
            return new Point(25 + CELL_SIZE / 2, BOARD_SIZE * CELL_SIZE + 25 + CELL_SIZE / 2);
        }

        // Calculate which row and column this position is in
        // Position 100 is at row 0, col 0 (top-left)
        // Position 1 is at row 9, col 0 (bottom-left)
        int positionIndex = 100 - position; // Convert so 100->0, 99->1, etc.
        int row = positionIndex / BOARD_SIZE;
        int col = positionIndex % BOARD_SIZE;

        // For odd rows (rows 1,3,5,7,9), reverse the column direction
        if (row % 2 == 1) {
            col = BOARD_SIZE - 1 - col;
        }

        int x = col * CELL_SIZE + 25 + CELL_SIZE / 2;
        int y = row * CELL_SIZE + 25 + CELL_SIZE / 2;

        return new Point(x, y);
    }

    public void updatePlayers(List<Player> players) {
        this.players = players;
        repaint();
    }
}
