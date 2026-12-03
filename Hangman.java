import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

public class Hangman extends JFrame {

    // The words are loaded from words.txt.
    private ArrayList<String> words = new ArrayList<>();

    // These lists keep track of the letters guessed by the player.
    private ArrayList<Character> correctLetters = new ArrayList<>();
    private ArrayList<Character> wrongLetters = new ArrayList<>();

    private String word;
    private int wrongGuesses = 0;
    private final int MAX_GUESSES = 6;
    private boolean gameOver = false;

    // Each position in the array is one stage of the Hangman drawing.
    private String[] hangmanPictures = {
        "",
        " O",
        " O\n |",
        " O\n/|",
        " O\n/|\\",
        " O\n/|\\\n/",
        " O\n/|\\\n/ \\"
    };

    private JLabel wordLabel;
    private JLabel correctLabel;
    private JLabel wrongLabel;
    private JLabel attemptsLabel;
    private JLabel drawingLabel;
    private JLabel messageLabel;

    private JTextField guessField;
    private JButton guessButton;
    private JButton newGameButton;

    public Hangman() {
        setTitle("Hangman Word Guessing Game");
        setSize(520, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(9, 1));

        JLabel titleLabel = new JLabel("HANGMAN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        drawingLabel = new JLabel("", SwingConstants.CENTER);
        drawingLabel.setFont(new Font("Monospaced", Font.BOLD, 20));

        wordLabel = new JLabel("", SwingConstants.CENTER);
        wordLabel.setFont(new Font("Arial", Font.BOLD, 28));

        correctLabel = new JLabel("", SwingConstants.CENTER);
        wrongLabel = new JLabel("", SwingConstants.CENTER);
        attemptsLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel = new JLabel("Guess a letter!", SwingConstants.CENTER);

        guessField = new JTextField(5);
        guessButton = new JButton("Guess Letter");
        newGameButton = new JButton("New Game");

        // The text box and button are placed in the same panel.
        JPanel guessPanel = new JPanel();
        guessPanel.add(new JLabel("Enter a letter:"));
        guessPanel.add(guessField);
        guessPanel.add(guessButton);

        add(titleLabel);
        add(drawingLabel);
        add(wordLabel);
        add(correctLabel);
        add(wrongLabel);
        add(attemptsLabel);
        add(guessPanel);
        add(messageLabel);
        add(newGameButton);

        guessButton.addActionListener(e -> makeGuess());
        guessField.addActionListener(e -> makeGuess());
        newGameButton.addActionListener(e -> startNewGame());

        loadWords();
        startNewGame();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Read the possible words from the text file.
    private void loadWords() {
        try {
            Scanner input = new Scanner(new File("words.txt"));

            while (input.hasNextLine()) {
                String nextWord = input.nextLine().trim().toLowerCase();

                // Only add words that contain letters.
                if (nextWord.matches("[a-z]+")) {
                    words.add(nextWord);
                }
            }

            input.close();

        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                    "words.txt was not found. Put it in the project folder.");
        }
    }

    // Pick a random word and reset the game.
    private void startNewGame() {
        if (words.size() < 1) {
            messageLabel.setText("No words found. Check words.txt.");
            guessField.setEnabled(false);
            guessButton.setEnabled(false);
            newGameButton.setEnabled(false);
            return;
        }

        Random random = new Random();
        word = words.get(random.nextInt(words.size()));

        correctLetters.clear();
        wrongLetters.clear();
        wrongGuesses = 0;
        gameOver = false;

        guessField.setText("");
        guessField.setEnabled(true);
        guessButton.setEnabled(true);
        messageLabel.setText("Guess a letter!");

        updateScreen();
        guessField.requestFocusInWindow();
    }

    // Check the letter entered by the player.
    private void makeGuess() {
        if (gameOver) {
            return;
        }

        String guess = guessField.getText().trim().toLowerCase();

        // Make sure the player enters one letter.
        if (guess.length() != 1 || !guess.matches("[a-z]")) {
            messageLabel.setText("Please enter one letter from A to Z.");
            guessField.setText("");
            guessField.requestFocusInWindow();
            return;
        }

        char letter = guess.charAt(0);

        // Do not count a letter that was already guessed.
        if (correctLetters.contains(letter) || wrongLetters.contains(letter)) {
            messageLabel.setText("You already guessed that letter.");
            guessField.setText("");
            guessField.requestFocusInWindow();
            return;
        }

        // Check if the letter is in the hidden word.
        if (word.indexOf(letter) >= 0) {
            correctLetters.add(letter);
            messageLabel.setText("Correct guess!");
        } else {
            wrongLetters.add(letter);
            wrongGuesses++;
            messageLabel.setText("That letter is not in the word.");
        }

        guessField.setText("");
        updateScreen();
        checkGame();
        guessField.requestFocusInWindow();
    }

    // Show the hidden word and update the game information.
    private void updateScreen() {
        String hiddenWord = "";

        // Check every letter in the word.
        for (int i = 0; i < word.length(); i++) {
            char letter = word.charAt(i);

            if (correctLetters.contains(letter)) {
                hiddenWord = hiddenWord + letter + " ";
            } else {
                hiddenWord = hiddenWord + "_ ";
            }
        }

        wordLabel.setText(hiddenWord);
        correctLabel.setText("Correct letters: " + correctLetters);
        wrongLabel.setText("Incorrect letters: " + wrongLetters);
        attemptsLabel.setText("Attempts remaining: "
                + (MAX_GUESSES - wrongGuesses));

        // Display the Hangman picture for the current number of wrong guesses.
        drawingLabel.setText("<html><pre>"
                + hangmanPictures[wrongGuesses].replace("\n", "<br>")
                + "</pre></html>");
    }

    // Check whether the player won or ran out of guesses.
    private void checkGame() {
        boolean playerWon = true;

        for (int i = 0; i < word.length(); i++) {
            if (!correctLetters.contains(word.charAt(i))) {
                playerWon = false;
                break;
            }
        }

        if (playerWon) {
            gameOver = true;
            messageLabel.setText("You won! The word was " + word + ".");
            finishGame("WIN");

        } else if (wrongGuesses >= MAX_GUESSES) {
            gameOver = true;
            wordLabel.setText(word);
            messageLabel.setText("You lost! The word was " + word + ".");
            finishGame("LOSS");
        }
    }

    // Save the word, result, and number of wrong guesses to a file.
    private void finishGame(String result) {
        guessField.setEnabled(false);
        guessButton.setEnabled(false);

        try {
            FileWriter output = new FileWriter("game_results.txt", true);

            output.write("Word: " + word
                    + " | Result: " + result
                    + " | Incorrect guesses: " + wrongGuesses
                    + System.lineSeparator());

            output.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "There was a problem saving the game result.");
        }

        // Ask the player if they want another round.
        int answer = JOptionPane.showConfirmDialog(this,
                "Would you like to play again?",
                "Game Over",
                JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            startNewGame();
        } else {
            dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Hangman());
    }
}
