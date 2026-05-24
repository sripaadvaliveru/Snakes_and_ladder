@echo off
echo Compiling Snakes and Ladders Game...
javac *.java
if %errorlevel% equ 0 (
    echo Compilation successful!
    echo Starting game...
    java SnakesAndLaddersGame
) else (
    echo Compilation failed!
    pause
)
