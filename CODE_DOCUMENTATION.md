# Snakes and Ladders Game - Complete Code Documentation

## Overview
This is a complete Snakes and Ladders board game implementation using Java AWT/Swing with 4 main classes working together. The game is a two-player game where each player takes turns rolling a die and moving their token across the board. The first player to reach the end of the board wins.

---

## 📁 File Structure

```
JAVAPROJECT/
├── Player.java              # Player data model
├── GameData.java            # Game configuration (snakes & ladders)
├── Board.java               # Visual game board (UI rendering)
├── SnakesAndLaddersGame.java # Main game logic and UI
├── run.bat                  # Quick run script
└── restart.bat              # Restart script
```

---

## 1️⃣ Player.java

### Purpose
Represents an individual player in the game. Stores player-specific information like name, position, color, and player number.

### Instance Variables
```java
private String name;          // Player's display name (e.g., "Player 1")
private int position;         // Current position on board (0-100)
private Color color;          // Player's token color
private int playerNumber;     // Player number (1, 2, 3, or 4)
```

### Constructor
```java
public Player(int playerNumber, Color color)
```
- Creates a new player with a number and color
- Automatically sets name to "Player X" where X is the player number
- Initializes position to 0 (start position, off the board)

### Methods

| Method | Return Type | Purpose |
|--------|-------------|---------|
| `getName()` | String | Returns the player's name |
| `getPosition()` | int | Returns current position (0-100) |
| `setPosition(int)` | void | Updates player's position |
| `getColor()` | Color | Returns player's token color |
| `getPlayerNumber()` | int | Returns player number (1-4) |
| `reset()` | void | Resets player position to 0 for new game |

### Usage Example
```java
Player player1 = new Player(1, Color.RED);
player1.setPosition(25);
int currentPos = player1.getPosition(); // Returns 25
```

---

## 2️⃣ GameData.java

### Purpose
Stores and manages all the snake and ladder positions on the game board. Acts as a configuration/database for the game.

### Instance Variables
```java
private Map<Integer, Integer> snakes;   // Snake positions (head → tail)
private Map<Integer, Integer> ladders;  // Ladder positions (bottom → top)
```

### Constructor
```java
public GameData()
```
- Creates and initializes all snake and ladder positions
- Calls `initializeSnakes()` and `initializeLadders()`

### Snake Positions (Head → Tail)
```java
99 → 78   // Near the end!
95 → 75
93 → 73
87 → 36   // Big fall
64 → 60
62 → 19   // Huge drop
54 → 34
17 → 7
```

### Ladder Positions (Bottom → Top)
```java
4  → 14
9  → 31
21 → 42
28 → 84   // Big climb!
36 → 44
51 → 67
71 → 91
80 → 100  // Direct win!
```

### Methods

| Method | Return Type | Purpose |
|--------|-------------|---------|
| `getSnakes()` | Map<Integer, Integer> | Returns all snake positions |
| `getLadders()` | Map<Integer, Integer> | Returns all ladder positions |
| `hasSnake(int position)` | boolean | Checks if position has a snake head |
| `hasLadder(int position)` | boolean | Checks if position has a ladder bottom |
| `getSnakeEnd(int position)` | int | Returns tail position for a snake |
| `getLadderEnd(int position)` | int | Returns top position for a ladder |

### Usage Example
```java
GameData data = new GameData();
if (data.hasLadder(28)) {
    int newPos = data.getLadderEnd(28); // Returns 84
}
```

---

## 3️⃣ Board.java

### Purpose
Custom Canvas component that visually renders the game board, including:
- 10×10 grid with numbers
- Visual snakes (curved lines with heads)
- Visual ladders (with rungs)
- Player tokens with numbers

### Constants
```java
private static final int CELL_SIZE = 50;    // Each cell is 50x50 pixels
private static final int BOARD_SIZE = 10;   // 10x10 board
private static final int TOKEN_SIZE = 20;   // Player token diameter
```

### Instance Variables
```java
private GameData gameData;        // Reference to game data
private List<Player> players;     // List of all players
```

### Constructor
```java
public Board(GameData gameData, List<Player> players)
```
- Sets up the board canvas
- Links to game data and players
- Sets preferred size: 550×550 pixels

### Main Methods

#### `paint(Graphics g)` - Override
**Purpose:** Main rendering method called whenever board needs to be drawn
**What it does:**
1. Converts Graphics to Graphics2D for better rendering
2. Enables anti-aliasing for smooth graphics
3. Calls three drawing methods in order:
   - `drawBoard(g2d)` - Draws the grid
   - `drawSnakesAndLadders(g2d)` - Draws snakes and ladders
   - `drawPlayers(g2d)` - Draws player tokens

#### `drawBoard(Graphics2D g)` - Private
**Purpose:** Draws the 10×10 game board with numbers

**Logic:**
```
Board Layout:
100 99 98 97 96 95 94 93 92 91   ← Row 0 (Left to Right)
81 82 83 84 85 86 87 88 89 90    ← Row 1 (Right to Left)
80 79 78 77 76 75 74 73 72 71    ← Row 2 (Left to Right)
...and so on
```

**What it draws:**
1. Alternating colored cells (light gray/dark gray)
2. Cell borders
3. Cell numbers (100 down to 1)
4. START position (position 0) below the board

**Key Code:**
```java
// Snake pattern: even rows go left-to-right, odd rows go right-to-left
int x = (row % 2 == 0) ? col * CELL_SIZE + 25 
                       : (BOARD_SIZE - 1 - col) * CELL_SIZE + 25;
```

#### `drawSnakesAndLadders(Graphics2D g)` - Private
**Purpose:** Draws all snakes and ladders visually on the board

**Ladders (Blue):**
- Two parallel blue lines
- Horizontal rungs connecting them (3 rungs per ladder)
- 4px stroke width

**Snakes (Green/Red):**
- Curved green body using cubic Bezier curves
- Red circular head (16px diameter) with black eye
- Green circular tail (12px diameter)
- 5px stroke width for body

**Key Code:**
```java
// Create smooth curve for snake
Path2D path = new Path2D.Double();
path.moveTo(head.x, head.y);
path.curveTo(ctrlX1, ctrlY1, ctrlX2, ctrlY2, tail.x, tail.y);
g.draw(path);
```

#### `getPositionCoordinates(int position)` - Private
**Purpose:** Converts board position (0-100) to pixel coordinates (x, y)

**Logic:**
```
Position 100 = Row 0, Col 0 (top-left)
Position 91  = Row 0, Col 9 (top-right)
Position 90  = Row 1, Col 9 (second row, right side)
Position 1   = Row 9, Col 0 (bottom-left)
Position 0   = Below the board (START)
```

**Algorithm:**
1. Calculate which row and column
2. For odd rows, reverse column direction (snake pattern)
3. Convert to pixel coordinates
4. Return center point of that cell

**Key Code:**
```java
int positionIndex = 100 - position;  // Flip numbering
int row = positionIndex / BOARD_SIZE;
int col = positionIndex % BOARD_SIZE;

// Odd rows go right-to-left
if (row % 2 == 1) {
    col = BOARD_SIZE - 1 - col;
}
```

#### `drawPlayers(Graphics2D g)` - Private
**Purpose:** Draws all player tokens on their current positions

**Smart Positioning:**
- Counts how many players are on each position
- Arranges multiple players to avoid overlap:
  - **1 player:** Centered
  - **2 players:** Side by side (±12px horizontal offset)
  - **3 players:** Triangle formation
  - **4 players:** Square formation (2×2 grid)

**What it draws for each token:**
1. Colored circle (20px diameter) in player's color
2. Black border (2px thick)
3. White player number inside the circle

**Key Code:**
```java
// Draw token
g.fillOval(x, y, TOKEN_SIZE, TOKEN_SIZE);

// Draw player number
g.drawString(playerNum, textX, textY);
```

#### `updatePlayers(List<Player> players)` - Public
**Purpose:** Updates the player list and triggers a redraw
- Called whenever players move
- Calls `repaint()` to refresh the visual board

---

## 4️⃣ SnakesAndLaddersGame.java

### Purpose
The main game class that contains:
- Game logic and rules
- User interface (buttons, labels, dice display)
- Event handling (dice rolls, player turns)
- Game state management

### Instance Variables

#### Game Components
```java
private Board board;                    // Visual game board
private GameData gameData;              // Snake/ladder data
private List<Player> players;           // All players in game
private int currentPlayerIndex;         // Whose turn it is (0-3)
private Random random;                  // For dice rolls
```

#### UI Components
```java
private Button rollDiceButton;          // "Roll Dice" button
private Button restartButton;           // "Restart Game" button
private Label dice1Label;               // Display for dice 1
private Label dice2Label;               // Display for dice 2
private Label totalLabel;               // Display for total roll
private Label currentPlayerLabel;       // Shows current player
private Label statusLabel;              // Status messages
private TextArea historyArea;           // Game move history
private Panel dicePanel;                // Panel containing dice displays
```

#### Game State
```java
private boolean gameStarted;            // Has game begun?
private boolean gameOver;               // Has someone won?
private int dice1Value;                 // Current dice 1 value
private int dice2Value;                 // Current dice 2 value
private boolean isAnimating;            // Is dice animation running?
```

#### Animation
```java
private Timer animationTimer;           // Timer for dice animation
private int animationFrame;             // Current animation frame
```

#### Player Colors
```java
private static final Color[] PLAYER_COLORS = {
    new Color(255, 50, 50),    // Red (Player 1)
    new Color(50, 150, 255),   // Blue (Player 2)
    new Color(50, 200, 50),    // Green (Player 3)
    new Color(255, 200, 50)    // Yellow (Player 4)
};
```

### Constructor
```java
public SnakesAndLaddersGame()
```

**What it does:**
1. Creates the main game window (Frame)
2. Initializes all game components
3. Sets up the UI by calling `setupUI()`
4. Shows player selection dialog
5. Sets window size to 900×700 pixels
6. Centers window on screen
7. Makes window non-resizable
8. Shows the window

### Major Methods

#### `setupUI()` - Private
**Purpose:** Creates and arranges all UI components

**Layout Structure:**
```
┌─────────────────────────────────────────┐
│         Top: Current Player Info        │
├──────────────────┬──────────────────────┤
│                  │  Right: Controls     │
│   Center: Board  │  - Dice Display      │
│   (Board.java)   │  - Roll Button       │
│                  │  - Restart Button    │
├──────────────────┴──────────────────────┤
│      Bottom: Game History (TextArea)    │
└─────────────────────────────────────────┘
```

**Components Created:**
1. **Board** (CENTER): The visual game board
2. **Right Panel** (EAST):
   - Current player label
   - Status label
   - Dice 1, Dice 2, Total displays
   - Roll Dice button (green)
   - Restart Game button (red)
3. **History Panel** (SOUTH):
   - Header label
   - Scrollable text area for move history

#### `showPlayerSelectionDialog()` - Private
**Purpose:** Shows dialog to select 2-4 players at game start

**What it does:**
1. Creates a modal dialog window
2. Shows a dropdown (Choice) with options: 2, 3, or 4 players
3. When "Start Game" is clicked:
   - Calls `initializePlayers(numPlayers)`
   - Closes dialog
   - Sets `gameStarted = true`
   - Updates display to show first player
   - Adds message to history

#### `initializePlayers(int numPlayers)` - Private
**Purpose:** Creates player objects for the game

**What it does:**
```java
players.clear();
for (int i = 0; i < numPlayers; i++) {
    players.add(new Player(i + 1, PLAYER_COLORS[i]));
}
board.updatePlayers(players);
```

#### `actionPerformed(ActionEvent e)` - Override
**Purpose:** Handles button clicks

**Logic:**
- If **Roll Dice** clicked → calls `rollDice()`
  - Only if game started, not over, and not animating
- If **Restart** clicked → calls `restartGame()`

#### `rollDice()` - Private
**Purpose:** Animates dice rolling and generates random values

**Animation Process:**
1. Sets `isAnimating = true`
2. Disables Roll Dice button
3. Starts a Timer that fires every 100ms
4. For **10 frames** (1 second):
   - Shows random dice values (animation effect)
5. After 10 frames:
   - Generates final dice values (1-6 each)
   - Stops animation
   - Calls `processDiceRoll()`
   - Re-enables button

**Key Code:**
```java
dice1Value = random.nextInt(6) + 1;  // Random 1-6
dice2Value = random.nextInt(6) + 1;
```

#### `processDiceRoll()` - Private
**Purpose:** Main game logic - processes the dice roll and moves the player

**Complete Flow:**

1. **Get player info:**
   ```java
   Player currentPlayer = players.get(currentPlayerIndex);
   int rollTotal = dice1Value + dice2Value;
   int oldPosition = currentPlayer.getPosition();
   ```

2. **Calculate new position:**
   ```java
   int newPosition = oldPosition + rollTotal;
   ```

3. **Check for bounce-back (overshooting 100):**
   ```java
   if (newPosition > 100) {
       newPosition = 100 - (newPosition - 100);
       // e.g., roll to 103 → bounce to 97
   }
   ```

4. **Update player position:**
   ```java
   currentPlayer.setPosition(newPosition);
   ```

5. **Check for ladder:**
   ```java
   if (gameData.hasLadder(newPosition)) {
       int ladderEnd = gameData.getLadderEnd(newPosition);
       currentPlayer.setPosition(ladderEnd);
       newPosition = ladderEnd;
   }
   ```

6. **Check for snake:**
   ```java
   if (gameData.hasSnake(newPosition)) {
       int snakeEnd = gameData.getSnakeEnd(newPosition);
       currentPlayer.setPosition(snakeEnd);
       newPosition = snakeEnd;
   }
   ```

7. **Add move to history:**
   - Shows complete move details with emojis
   - Format: `Player X rolled A + B = C (from D) → moved to E [Final: F]`

8. **Check for win:**
   ```java
   if (newPosition == 100) {
       gameOver = true;
       showWinDialog(currentPlayer);
   }
   ```

9. **Move to next player:**
   ```java
   currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
   ```

10. **Update board:**
    ```java
    board.updatePlayers(players);
    ```

#### `updateCurrentPlayerDisplay()` - Private
**Purpose:** Updates the UI to show whose turn it is

**What it does:**
- Updates current player label with name and position
- Sets text color to player's color
- Updates status label to "Roll the dice!"

**Display Format:**
```
Current: Player 2 (Pos: 45)
Roll the dice!
```

#### `addToHistory(String message)` - Private
**Purpose:** Adds a message to the game history

**What it does:**
1. Appends message with newline to TextArea
2. Auto-scrolls to bottom to show latest message

**Example Messages:**
```
Game started with 3 players!
Player 1 rolled 3 + 4 = 7 (from 0) → moved to 7 [Final: 7]
Player 2 rolled 2 + 2 = 4 (from 0) → moved to 4 → 🪜 Climbed ladder from 4 to 14! [Final: 14]
Player 1 rolled 5 + 4 = 9 (from 7) → moved to 16 [Final: 16]
🎉 Player 3 WINS THE GAME! 🎉
```

#### `showWinDialog(Player winner)` - Private
**Purpose:** Shows a popup dialog when a player wins

**What it displays:**
- Winner's message with emoji: "🎉 Player X Wins! 🎉"
- Text in winner's color
- Close button to dismiss dialog

#### `restartGame()` - Private
**Purpose:** Resets the game to play again with same players

**What it does:**
1. **Reset all players:**
   ```java
   for (Player player : players) {
       player.reset();  // Sets position to 0
   }
   ```

2. **Reset game state:**
   ```java
   currentPlayerIndex = 0;
   gameOver = false;
   dice1Value = 0;
   dice2Value = 0;
   ```

3. **Reset UI:**
   - Clear dice displays
   - Clear history
   - Update current player display
   - Enable Roll Dice button

4. **Update board:**
   ```java
   board.updatePlayers(players);
   ```

#### `main(String[] args)` - Public Static
**Purpose:** Entry point of the program

**What it does:**
```java
new SnakesAndLaddersGame();
```
- Creates and starts a new game

---

## 🔄 How Everything Works Together

### Game Start Flow:
```
1. main() creates SnakesAndLaddersGame
2. Constructor calls setupUI() → creates all UI
3. Constructor calls showPlayerSelectionDialog()
4. User selects number of players
5. initializePlayers() creates Player objects
6. Board gets player list and draws initial state
7. Game ready! Player 1's turn
```

### Turn Flow:
```
1. Player clicks "Roll Dice"
2. actionPerformed() calls rollDice()
3. Dice animation runs for 1 second
4. processDiceRoll() executes game logic:
   a. Calculate new position
   b. Check bounce-back
   c. Check ladder
   d. Check snake
   e. Check win condition
   f. Update history
   g. Move to next player
5. board.updatePlayers() redraws board
6. Next player's turn
```

### Class Interactions:
```
SnakesAndLaddersGame (Main Controller)
    │
    ├──→ uses GameData (to check snakes/ladders)
    │
    ├──→ manages List<Player> (player positions)
    │
    └──→ displays Board (visual rendering)
             │
             └──→ reads GameData (to draw snakes/ladders)
             └──→ reads Players (to draw tokens)
```

---

## 🎯 Key Game Rules Implemented

1. **Start Position:** Players start at position 0 (off board)
2. **Two Dice:** Roll two dice, move by total (2-12)
3. **Exact Win:** Must land exactly on 100
4. **Bounce Back:** If you would go past 100, bounce back
   - Example: At 95, roll 8 → go to 103 → bounce to 97
5. **Ladder Priority:** Ladders are checked before snakes
6. **Turn Order:** Rotates through all players in order
7. **Win Condition:** First to reach exactly 100 wins

---

## 📊 Data Flow Example

**Example Turn: Player 1 at position 26, rolls 2 + 2 = 4**

```java
// In processDiceRoll()
oldPosition = 26
rollTotal = 4
newPosition = 26 + 4 = 30

// No bounce-back (30 < 100)
currentPlayer.setPosition(30)

// Check ladder at 30? NO
// Check snake at 30? NO

// History: "Player 1 rolled 2 + 2 = 4 (from 26) → moved to 30 [Final: 30]"

// Not at 100, so not winner
// Move to next player
currentPlayerIndex = 1  // Now Player 2's turn

// Redraw board with new positions
board.updatePlayers(players)
```

---

## 🛠️ Technical Details

### Libraries Used
```java
import java.awt.*;              // AWT components (Frame, Canvas, etc.)
import java.awt.event.*;        // Event handling
import java.awt.geom.Path2D;   // For curved snake drawings
import java.util.ArrayList;     // Dynamic player list
import java.util.HashMap;       // Snake/ladder storage
import java.util.List;          // List interface
import java.util.Map;           // Map interface
import java.util.Random;        // Random dice rolls
import javax.swing.*;           // Timer for animation
```

### Design Patterns Used
- **Model-View-Controller (MVC):**
  - Model: Player, GameData
  - View: Board
  - Controller: SnakesAndLaddersGame

- **Observer Pattern:**
  - Board observes player list changes
  - Redraws when `updatePlayers()` is called

---

## 📝 Summary

| File | Lines | Purpose |
|------|-------|---------|
| **Player.java** | ~40 | Player data model |
| **GameData.java** | ~65 | Game configuration |
| **Board.java** | ~220 | Visual rendering |
| **SnakesAndLaddersGame.java** | ~415 | Main game logic & UI |
| **Total** | ~740 | Complete game |

This implementation showcases:
- ✅ Object-Oriented Programming
- ✅ UI/Graphics programming with AWT
- ✅ Event-driven architecture
- ✅ Game logic implementation
- ✅ Animation techniques
- ✅ Clean code organization

---

**Created:** December 2025  
**Language:** Java  
**Framework:** AWT/Swing  
**Type:** Desktop GUI Application
