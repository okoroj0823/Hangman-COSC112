import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Hangman extends JFrame {

    // These variables keep track of the game.
    private ArrayList<String> words = new ArrayList<String>();
    private ArrayList<Character> guessedLetters = new ArrayList<Character>();

    private String word;
    private int incorrectGuesses;
    private final int MAX_GUESSES = 6;

    // These are the parts of the window that change during the game.
    private JLabel wordLabel;
    private JLabel guessedLabel;
    private JLabel attemptsLabel;
    private JLabel messageLabel;
    private JLabel drawingLabel;
    private JTextField guessField;
    private JButton guessButton;
    private JButton newGameButton;

    // Each position in this array is a different stage of the drawing.
    private String[] hangmanStages = {
        "",
        "O",
        "O\n|",
        "O\n/|",
        "O\n/|\\",
        "O\n/|\\\n/",
        "O\n/|\\\n/ \\"
    };

    public Hangman() {
        setTitle("COSC 112 - Hangman");
        setSize(520, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Use a simple layout so the game is easy to follow.
        setLayout(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("HANGMAN GAME", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(5, 1, 5, 5));

        drawingLabel = new JLabel("", SwingConstants.CENTER);
        drawingLabel.setFont(new Font("Monospaced", Font.PLAIN, 20));

        wordLabel = new JLabel("", SwingConstants.CENTER);
        wordLabel.setFont(new Font("Arial", Font.BOLD, 30));

        guessedLabel = new JLabel("Guessed letters: ", SwingConstants.CENTER);
        attemptsLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel = new JLabel("Guess a letter to begin.", SwingConstants.CENTER);

        centerPanel.add(drawingLabel);
        centerPanel.add(wordLabel);
        centerPanel.add(guessedLabel);
        centerPanel.add(attemptsLabel);
        centerPanel.add(messageLabel);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        guessField = new JTextField(5);
        guessButton = new JButton("Guess Letter");
        newGameButton = new JButton("New Game");

        bottomPanel.add(new JLabel("Your guess:"));
        bottomPanel.add(guessField);
        bottomPanel.add(guessButton);
        bottomPanel.add(newGameButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // The button and Enter key both submit a guess.
        guessButton.addActionListener(e -> makeGuess());
        guessField.addActionListener(e -> makeGuess());
        newGameButton.addActionListener(e -> startNewGame());

        loadWords();

        if (words.size() == 0) {
            JOptionPane.showMessageDialog(this,
                "No words were found. Check that words.txt is in this folder.");
            guessButton.setEnabled(false);
            guessField.setEnabled(false);
        } else {
            startNewGame();
        }
    }

    // Read the possible words from words.txt.
    private void loadWords() {
        try {
            Scanner input = new Scanner(new File("words.txt"));

            while (input.hasNextLine()) {
                String nextWord = input.nextLine().trim().toLowerCase();

                if (!nextWord.isEmpty() && nextWord.matches("[a-z]+")) {
                    words.add(nextWord);
                }
            }

            input.close();
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                "Could not find words.txt. Keep it beside Hangman.java.");
        }
    }

    // Pick a new word and reset the game.
    private void startNewGame() {
        if (words.size() == 0) {
            return;
        }

        Random random = new Random();
        word = words.get(random.nextInt(words.size()));

        guessedLetters.clear();
        incorrectGuesses = 0;

        guessField.setText("");
        guessField.setEnabled(true);
        guessButton.setEnabled(true);
        messageLabel.setText("Guess a letter!");

        updateScreen();
        guessField.requestFocusInWindow();
    }

    // Check the letter entered by the player.
    private void makeGuess() {
        String guess = guessField.getText().trim().toLowerCase();
        guessField.setText("");

        if (guess.length() != 1 || guess.charAt(0) < 'a' || guess.charAt(0) > 'z') {
            messageLabel.setText("Please enter one letter from A to Z.");
            guessField.requestFocusInWindow();
            return;
        }

        char letter = guess.charAt(0);

        if (guessedLetters.contains(letter)) {
            messageLabel.setText("You already guessed that letter.");
            guessField.requestFocusInWindow();
            return;
        }

        guessedLetters.add(letter);

        if (word.indexOf(letter) == -1) {
            incorrectGuesses++;
            messageLabel.setText("That letter is not in the word.");
        } else {
            messageLabel.setText("Good guess!");
        }

        updateScreen();
        checkGame();
        guessField.requestFocusInWindow();
    }

    // Show the letters found so far and update the other information.
    private void updateScreen() {
        String hiddenWord = "";

        for (int i = 0; i < word.length(); i++) {
            char letter = word.charAt(i);

            if (guessedLetters.contains(letter)) {
                hiddenWord += letter + " ";
            } else {
                hiddenWord += "_ ";
            }
        }

        wordLabel.setText(hiddenWord);
        guessedLabel.setText("Guessed letters: " + guessedLetters);
        attemptsLabel.setText("Incorrect guesses: " + incorrectGuesses
            + " / " + MAX_GUESSES + "    Remaining: " + (MAX_GUESSES - incorrectGuesses));

        // HTML keeps the drawing on separate lines inside the label.
        String drawing = hangmanStages[incorrectGuesses].replace("\n", "<br>");
        drawingLabel.setText("<html><div style='text-align:center'>" + drawing + "</div></html>");
    }

    // Decide whether the player has won or lost.
    private void checkGame() {
        boolean won = true;

        for (int i = 0; i < word.length(); i++) {
            if (!guessedLetters.contains(word.charAt(i))) {
                won = false;
                break;
            }
        }

        if (won) {
            messageLabel.setText("You won! The word was " + word + ".");
            finishGame("WIN");
        } else if (incorrectGuesses >= MAX_GUESSES) {
            wordLabel.setText(word);
            messageLabel.setText("You lost. The word was " + word + ".");
            finishGame("LOSS");
        }
    }

    // Save the result after a round is finished.
    private void finishGame(String result) {
        guessButton.setEnabled(false);
        guessField.setEnabled(false);

        try {
            FileWriter output = new FileWriter("game_results.txt", true);
            output.write("Word: " + word
                + " | Result: " + result
                + " | Incorrect guesses: " + incorrectGuesses
                + System.lineSeparator());
            output.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "The game ended, but the result could not be saved.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Hangman game = new Hangman();
            game.setVisible(true);
        });
    }
}
