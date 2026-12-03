COSC 112 - HANGMAN PROJECT

FILES
- Hangman.java: the Java game
- words.txt: the list of possible words
- Run_Hangman.bat: compiles and starts the game on Windows
- game_results.txt: created automatically after the first finished game

HOW TO RUN
1. Install a Java JDK (not only the Java runtime). The JDK includes javac.
2. Keep all the project files together in this folder.
3. Double-click Run_Hangman.bat.

You can also open this folder in VS Code and use the terminal:
    javac Hangman.java
    java Hangman

HOW TO PLAY
- Enter one letter from A to Z.
- Press Enter or click Guess Letter.
- Correct guesses reveal every matching letter.
- Incorrect guesses use one of the six attempts.
- New Game starts another round.
- Completed wins and losses are added to game_results.txt.

NOTES
- Do not try to run words.txt. It is only a text file containing the word list.
- If Windows says javac is not recognized, install a JDK and restart VS Code.
- The program uses Java Swing and standard Java libraries only.
