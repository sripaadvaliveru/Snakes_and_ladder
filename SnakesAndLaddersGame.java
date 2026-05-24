import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

/**
 * Main Snakes and Ladders Game with AWT/Swing
 */
public class SnakesAndLaddersGame extends Frame implements ActionListener {
    // Game components
    private Board board;
    private GameData gameData;
    private List<Player> players;
    private int currentPlayerIndex;
    private Random random;

    // UI Components
    private Button rollDiceButton;
    private Button restartButton;
    private Label dice1Label;
    private Label dice2Label;
    private Label totalLabel;
    private Label currentPlayerLabel;
    private Label statusLabel;
    private TextArea historyArea;
    private Panel dicePanel;

    // Game state
    private boolean gameStarted;
    private boolean gameOver;
    private int dice1Value;
    private int dice2Value;
    private boolean isAnimating;

    // Animation
    private Timer animationTimer;
    private int animationFrame;

    // Colors for players
    private static final Color[] PLAYER_COLORS = {
            new Color(255, 50, 50), // Red
            new Color(50, 150, 255), // Blue
            new Color(50, 200, 50), // Green
            new Color(255, 200, 50) // Yellow
    };

    public SnakesAndLaddersGame() {
        super("Snakes and Ladders Game");

        gameData = new GameData();
        players = new ArrayList<>();
        random = new Random();
        currentPlayerIndex = 0;
        gameStarted = false;
        gameOver = false;
        isAnimating = false;

        setupUI();
        showPlayerSelectionDialog();

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                System.exit(0);
            }
        });

        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));

        // Create board panel
        board = new Board(gameData, players);
        add(board, BorderLayout.CENTER);

        // Right panel for controls and info
        Panel rightPanel = new Panel();
        rightPanel.setLayout(new BorderLayout(5, 5));
        rightPanel.setPreferredSize(new Dimension(280, 600));
        rightPanel.setBackground(new Color(240, 240, 240));

        // Current player panel
        Panel playerPanel = new Panel();
        playerPanel.setLayout(new BorderLayout());
        playerPanel.setBackground(new Color(255, 255, 255));
        currentPlayerLabel = new Label("Current Player: ", Label.CENTER);
        currentPlayerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        currentPlayerLabel.setForeground(new Color(50, 50, 50));
        playerPanel.add(currentPlayerLabel, BorderLayout.NORTH);

        statusLabel = new Label("Roll the dice!", Label.CENTER);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusLabel.setForeground(new Color(100, 100, 100));
        playerPanel.add(statusLabel, BorderLayout.CENTER);

        rightPanel.add(playerPanel, BorderLayout.NORTH);

        // Dice panel
        dicePanel = new Panel();
        dicePanel.setLayout(new GridLayout(3, 2, 10, 10));
        dicePanel.setBackground(new Color(255, 255, 255));
        dicePanel.setPreferredSize(new Dimension(260, 150));

        Label dice1LabelText = new Label("Dice 1:", Label.CENTER);
        dice1LabelText.setFont(new Font("Arial", Font.BOLD, 14));
        dicePanel.add(dice1LabelText);

        dice1Label = new Label("?", Label.CENTER);
        dice1Label.setFont(new Font("Arial", Font.BOLD, 36));
        dice1Label.setBackground(Color.WHITE);
        dice1Label.setForeground(new Color(220, 20, 60));
        dicePanel.add(dice1Label);

        Label dice2LabelText = new Label("Dice 2:", Label.CENTER);
        dice2LabelText.setFont(new Font("Arial", Font.BOLD, 14));
        dicePanel.add(dice2LabelText);

        dice2Label = new Label("?", Label.CENTER);
        dice2Label.setFont(new Font("Arial", Font.BOLD, 36));
        dice2Label.setBackground(Color.WHITE);
        dice2Label.setForeground(new Color(220, 20, 60));
        dicePanel.add(dice2Label);

        Label totalLabelText = new Label("Total:", Label.CENTER);
        totalLabelText.setFont(new Font("Arial", Font.BOLD, 14));
        dicePanel.add(totalLabelText);

        totalLabel = new Label("0", Label.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 36));
        totalLabel.setBackground(Color.WHITE);
        totalLabel.setForeground(new Color(0, 128, 0));
        dicePanel.add(totalLabel);

        Panel dicePanelWrapper = new Panel();
        dicePanelWrapper.setLayout(new FlowLayout());
        dicePanelWrapper.add(dicePanel);
        rightPanel.add(dicePanelWrapper, BorderLayout.CENTER);

        // Control buttons
        Panel buttonPanel = new Panel();
        buttonPanel.setLayout(new GridLayout(2, 1, 5, 10));
        buttonPanel.setBackground(new Color(240, 240, 240));

        rollDiceButton = new Button("Roll Dice");
        rollDiceButton.setFont(new Font("Arial", Font.BOLD, 16));
        rollDiceButton.setBackground(new Color(76, 175, 80));
        rollDiceButton.setForeground(Color.WHITE);
        rollDiceButton.addActionListener(this);
        buttonPanel.add(rollDiceButton);

        restartButton = new Button("Restart Game");
        restartButton.setFont(new Font("Arial", Font.BOLD, 14));
        restartButton.setBackground(new Color(244, 67, 54));
        restartButton.setForeground(Color.WHITE);
        restartButton.addActionListener(this);
        buttonPanel.add(restartButton);

        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.EAST);

        // History panel at bottom
        Panel historyPanel = new Panel();
        historyPanel.setLayout(new BorderLayout());
        historyPanel.setPreferredSize(new Dimension(900, 120));

        Label historyLabel = new Label("Game History", Label.CENTER);
        historyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        historyPanel.add(historyLabel, BorderLayout.NORTH);

        historyArea = new TextArea("", 5, 80, TextArea.SCROLLBARS_VERTICAL_ONLY);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        historyArea.setBackground(new Color(250, 250, 250));
        historyPanel.add(historyArea, BorderLayout.CENTER);

        add(historyPanel, BorderLayout.SOUTH);
    }

    private void showPlayerSelectionDialog() {
        Dialog dialog = new Dialog(this, "Select Number of Players", true);
        dialog.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        dialog.setSize(400, 150);
        dialog.setLocationRelativeTo(this);

        Label label = new Label("Select number of players (2-4):");
        label.setFont(new Font("Arial", Font.BOLD, 14));
        dialog.add(label);

        Choice playerChoice = new Choice();
        playerChoice.add("2 Players");
        playerChoice.add("3 Players");
        playerChoice.add("4 Players");
        playerChoice.setFont(new Font("Arial", Font.PLAIN, 14));
        dialog.add(playerChoice);

        Button startButton = new Button("Start Game");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setBackground(new Color(76, 175, 80));
        startButton.setForeground(Color.WHITE);
        startButton.addActionListener(e -> {
            int numPlayers = playerChoice.getSelectedIndex() + 2;
            initializePlayers(numPlayers);
            dialog.dispose();
            gameStarted = true;
            updateCurrentPlayerDisplay();
            addToHistory("Game started with " + numPlayers + " players!");
        });
        dialog.add(startButton);

        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dialog.dispose();
                dispose();
                System.exit(0);
            }
        });

        dialog.setVisible(true);
    }

    private void initializePlayers(int numPlayers) {
        players.clear();
        for (int i = 0; i < numPlayers; i++) {
            players.add(new Player(i + 1, PLAYER_COLORS[i]));
        }
        board.updatePlayers(players);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == rollDiceButton) {
            if (gameStarted && !gameOver && !isAnimating) {
                rollDice();
            }
        } else if (e.getSource() == restartButton) {
            restartGame();
        }
    }

    private void rollDice() {
        isAnimating = true;
        rollDiceButton.setEnabled(false);
        animationFrame = 0;

        // Animate dice rolling
        animationTimer = new Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (animationFrame < 10) {
                    // Show random numbers during animation
                    int temp1 = random.nextInt(6) + 1;
                    int temp2 = random.nextInt(6) + 1;
                    dice1Label.setText(String.valueOf(temp1));
                    dice2Label.setText(String.valueOf(temp2));
                    totalLabel.setText(String.valueOf(temp1 + temp2));
                    animationFrame++;
                } else {
                    // Final roll
                    dice1Value = random.nextInt(6) + 1;
                    dice2Value = random.nextInt(6) + 1;
                    dice1Label.setText(String.valueOf(dice1Value));
                    dice2Label.setText(String.valueOf(dice2Value));
                    totalLabel.setText(String.valueOf(dice1Value + dice2Value));

                    animationTimer.stop();
                    isAnimating = false;

                    // Process the move
                    processDiceRoll();
                    rollDiceButton.setEnabled(true);
                }
            }
        });
        animationTimer.start();
    }

    private void processDiceRoll() {
        Player currentPlayer = players.get(currentPlayerIndex);
        int rollTotal = dice1Value + dice2Value;
        int oldPosition = currentPlayer.getPosition();
        int newPosition = oldPosition + rollTotal;

        String moveMessage = currentPlayer.getName() + " rolled " + dice1Value + " + " + dice2Value + " = " + rollTotal;
        moveMessage += " (from " + oldPosition + ")";

        // Check if player can move (must land exactly on 100)
        if (newPosition > 100) {
            newPosition = 100 - (newPosition - 100); // Bounce back
            moveMessage += " → Would reach " + (oldPosition + rollTotal) + " but bounced back to " + newPosition;
        } else {
            moveMessage += " → moved to " + newPosition;
        }

        currentPlayer.setPosition(newPosition);
        int positionBeforeSpecial = newPosition; // Track position before ladder/snake

        // Check for ladder
        if (gameData.hasLadder(newPosition)) {
            int ladderEnd = gameData.getLadderEnd(newPosition);
            moveMessage += " → 🪜 Climbed ladder from " + newPosition + " to " + ladderEnd + "!";
            currentPlayer.setPosition(ladderEnd);
            newPosition = ladderEnd;
        }

        // Check for snake
        if (gameData.hasSnake(newPosition)) {
            int snakeEnd = gameData.getSnakeEnd(newPosition);
            moveMessage += " → 🐍 Bit by snake! Slid from " + newPosition + " to " + snakeEnd + "!";
            currentPlayer.setPosition(snakeEnd);
            newPosition = snakeEnd;
        }

        // Add final position summary
        if (newPosition != positionBeforeSpecial || newPosition != oldPosition + rollTotal) {
            moveMessage += " [Final: " + newPosition + "]";
        }

        addToHistory(moveMessage);

        // Check for win
        if (newPosition == 100) {
            gameOver = true;
            statusLabel.setText(currentPlayer.getName() + " WINS!");
            statusLabel.setForeground(currentPlayer.getColor());
            addToHistory("🎉 " + currentPlayer.getName() + " WINS THE GAME! 🎉");
            rollDiceButton.setEnabled(false);
            showWinDialog(currentPlayer);
        } else {
            // Move to next player
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            updateCurrentPlayerDisplay();
        }

        board.updatePlayers(players);
    }

    private void updateCurrentPlayerDisplay() {
        Player currentPlayer = players.get(currentPlayerIndex);
        currentPlayerLabel
                .setText("Current: " + currentPlayer.getName() + " (Pos: " + currentPlayer.getPosition() + ")");
        currentPlayerLabel.setForeground(currentPlayer.getColor());
        statusLabel.setText("Roll the dice!");
        statusLabel.setForeground(new Color(100, 100, 100));
    }

    private void addToHistory(String message) {
        historyArea.append(message + "\n");
        // Auto-scroll to bottom
        historyArea.setCaretPosition(historyArea.getText().length());
    }

    private void showWinDialog(Player winner) {
        Dialog winDialog = new Dialog(this, "Game Over!", true);
        winDialog.setLayout(new BorderLayout(10, 10));
        winDialog.setSize(300, 150);
        winDialog.setLocationRelativeTo(this);

        Label winLabel = new Label("🎉 " + winner.getName() + " Wins! 🎉", Label.CENTER);
        winLabel.setFont(new Font("Arial", Font.BOLD, 18));
        winLabel.setForeground(winner.getColor());
        winDialog.add(winLabel, BorderLayout.CENTER);

        Button closeButton = new Button("Close");
        closeButton.setFont(new Font("Arial", Font.BOLD, 14));
        closeButton.addActionListener(e -> winDialog.dispose());

        Panel buttonPanel = new Panel();
        buttonPanel.add(closeButton);
        winDialog.add(buttonPanel, BorderLayout.SOUTH);

        winDialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                winDialog.dispose();
            }
        });

        winDialog.setVisible(true);
    }

    private void restartGame() {
        // Reset all players
        for (Player player : players) {
            player.reset();
        }

        // Reset game state
        currentPlayerIndex = 0;
        gameOver = false;
        dice1Value = 0;
        dice2Value = 0;
        dice1Label.setText("?");
        dice2Label.setText("?");
        totalLabel.setText("0");

        // Clear history
        historyArea.setText("");
        addToHistory("Game restarted!");

        // Update display
        updateCurrentPlayerDisplay();
        rollDiceButton.setEnabled(true);
        board.updatePlayers(players);
    }

    public static void main(String[] args) {
        new SnakesAndLaddersGame();
    }
}
