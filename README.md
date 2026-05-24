# Snakes and Ladders Game - Java AWT

A complete implementation of the classic Snakes and Ladders board game using Java AWT/Swing.

## Features

### Game Configuration
- **Player Selection**: Choose 2-4 players at game start
- **Board Size**: Classic 10×10 board (positions 1-100)
- **Starting Position**: Players start at position 0 (off the board)

### Game Rules Implemented
- **Two Dice**: Players roll two dice (total range: 2-12)
- **Exact Landing Required**: Must land exactly on 100 to win
- **Bounce Back**: If dice roll exceeds 100, player bounces back (e.g., roll 103 → position 97)
- **Standard Snakes & Ladders**: 
  - **Ladders** (climb up): 4→14, 9→31, 21→42, 28→84, 36→44, 51→67, 71→91, 80→100
  - **Snakes** (slide down): 17→7, 54→34, 62→19, 64→60, 87→36, 93→73, 95→75, 99→78

### Visual Features
- **Animated Dice Rolling**: Visual rolling animation before final result
- **Color-Coded Players**: Each player has a unique color:
  - Player 1: Red
  - Player 2: Blue
  - Player 3: Green
  - Player 4: Yellow
- **Visual Snakes & Ladders**: 
  - Snakes drawn with curved paths, red heads, and green bodies
  - Ladders drawn with blue parallel lines and rungs
- **Current Player Highlight**: Shows current player's name and position in their color
- **Smart Token Positioning**: Multiple players on the same square are arranged to avoid overlap

### User Interface
- **Game Board**: 10×10 grid with alternating cell colors and numbers
- **Dice Display**: Shows both dice values and total
- **Current Player Panel**: Highlights whose turn it is with position info
- **Game History**: Scrollable text area showing complete move history including:
  - Dice rolls
  - Position changes
  - Snake encounters
  - Ladder climbs
  - Bounce-back notifications
  - Win announcements
- **Control Buttons**:
  - **Roll Dice**: Roll the dice and move
  - **Restart Game**: Reset the game while keeping same players

### Edge Cases Handled
1. **Multiple players on same square**: Tokens arranged in formations (side-by-side, triangle, or square)
2. **Overshooting 100**: Bounce-back calculation
3. **Snake after ladder**: Checked in correct order
4. **Win condition**: Exact landing on 100
5. **Game state management**: Prevents rolling during animation or after game over
6. **Player turns**: Automatic rotation after each turn

## How to Compile and Run

### Compile:
```bash
javac *.java
```

### Run:
```bash
java SnakesAndLaddersGame
```

## How to Play

1. **Start the Game**: Select number of players (2-4) from the dialog
2. **Roll Dice**: Click "Roll Dice" button to roll both dice
3. **Watch Animation**: Dice will animate before showing final result
4. **Move**: Your token automatically moves based on the roll
5. **Snakes & Ladders**: 
   - Landing on a ladder bottom → climb up
   - Landing on a snake head → slide down
6. **Win**: First player to land exactly on 100 wins!
7. **Restart**: Click "Restart Game" to play again with the same players

## File Structure

- **SnakesAndLaddersGame.java**: Main game class with UI and game logic
- **Board.java**: Custom canvas for drawing the game board
- **Player.java**: Player data model
- **GameData.java**: Snake and ladder position data

## Requirements

- Java Development Kit (JDK) 8 or higher
- No external dependencies required (uses built-in AWT/Swing)

## Game Screenshots Description

The game window includes:
- Left side: Visual board with snakes (curved green/red) and ladders (blue)
- Right side: Dice display, current player info, and control buttons
- Bottom: Scrollable game history panel

Enjoy playing! 🎲🐍🪜
