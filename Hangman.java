import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

public class Hangman {
    private ArrayList<String> words = new ArrayList<>();
    private ArrayList<Character> correctLetters = new ArrayList<>();
    private ArrayList<Character> wrongLetters = new ArrayList<>();

    private String word;
    private int wrongGuesses = 0;
    private final int MAX_GUESSES = 6;
    private boolean gameOver = false;

    private String[] hangmanPictures = {
        " +---+\n |   |\n     |\n     |\n     |\n     |\n======= ",
        " +---+\n |   |\n O   |\n     |\n     |\n     |\n======= ",
        " +---+\n |   |\n O   |\n |   |\n     |\n     |\n======= ",
        " +---+\n |   |\n O   |\n/|   |\n     |\n     |\n======= ",
        " +---+\n |   |\n O   |\n/|\\  |\n     |\n     |\n======= ",
        " +---+\n |   |\n O   |\n/|\\  |\n/    |\n     |\n======= ",
        " +---+\n |   |\n O   |\n/|\\  |\n/ \\  |\n     |\n======= "
    };

    private JFrame frame;
    private JLabel drawingLabel;
    private JLabel wordLabel;
    private JLabel correctLabel;
    private JLabel wrongLabel;
    private JLabel attemptsLabel;
    private JLabel messageLabel;
    private JTextField guessField;

    public Hangman() {
        loadWords();

        frame = new JFrame("Hangman Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 600);
        frame.setLayout(new GridLayout(9, 1, 5, 5));

        JLabel titleLabel = new JLabel("HANGMAN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        drawingLabel = new JLabel("", SwingConstants.CENTER);
        drawingLabel.setFont(new Font("Monospaced", Font.PLAIN, 16));

        wordLabel = new JLabel("", SwingConstants.CENTER);
        wordLabel.setFont(new Font("Arial", Font.BOLD, 24));

        correctLabel = new JLabel("", SwingConstants.CENTER);
        wrongLabel = new JLabel("", SwingConstants.CENTER);
        attemptsLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel = new JLabel("Guess a letter!", SwingConstants.CENTER);

        JPanel guessPanel = new JPanel();
        guessField = new JTextField(5);
        JButton guessButton = new JButton("Guess Letter");
        guessPanel.add(new JLabel("Letter: "));
        guessPanel.add(guessField);
        guessPanel.add(guessButton);

        JButton newGameButton = new JButton("New Game");

        frame.add(titleLabel);
        frame.add(drawingLabel);
        frame.add(wordLabel);
        frame.add(correctLabel);
        frame.add(wrongLabel);
        frame.add(attemptsLabel);
        frame.add(guessPanel);
        frame.add(messageLabel);
        frame.add(newGameButton);

        guessButton.addActionListener(e -> makeGuess());
        guessField.addActionListener(e -> makeGuess());
        newGameButton.addActionListener(e -> startNewGame());

        startNewGame();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void loadWords() {
        try {
            Scanner input = new Scanner(new File("words.txt"));
            while (input.hasNextLine()) {
                String nextWord = input.nextLine().trim().toLowerCase();
                if (nextWord.matches("[a-z]+")) {
                    words.add(nextWord);
                }
            }
            input.close();
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "Could not find words.txt. Keep it in the same folder as Hangman.java.");
        }
    }

    private void startNewGame() {
        if (words.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No words were loaded. Check words.txt.");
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
        messageLabel.setText("Guess a letter!");
        updateScreen();
        guessField.requestFocusInWindow();
    }

    private void makeGuess() {
        if (gameOver) {
            return;
        }

        String guessText = guessField.getText().trim().toLowerCase();
        guessField.setText("");

        if (guessText.length() != 1 || !Character.isLetter(guessText.charAt(0))) {
            messageLabel.setText("Enter one letter from A to Z.");
            guessField.requestFocusInWindow();
            return;
        }

        char guess = guessText.charAt(0);

        if (correctLetters.contains(guess) || wrongLetters.contains(guess)) {
            messageLabel.setText("You already guessed that letter.");
            guessField.requestFocusInWindow();
            return;
        }

        if (word.indexOf(guess) >= 0) {
            correctLetters.add(guess);
            messageLabel.setText("Correct guess!");
        } else {
            wrongLetters.add(guess);
            wrongGuesses++;
            messageLabel.setText("Wrong guess!");
        }

        updateScreen();
        checkGame();
        guessField.requestFocusInWindow();
    }

    private void updateScreen() {
        drawingLabel.setText("<html><pre>" +
            hangmanPictures[wrongGuesses].replace("\n", "<br>") + "</pre></html>");

        String hiddenWord = "";
        for (int i = 0; i < word.length(); i++) {
            char letter = word.charAt(i);
            if (correctLetters.contains(letter)) {
                hiddenWord += letter + " ";
            } else {
                hiddenWord += "_ ";
            }
        }

        wordLabel.setText(hiddenWord);
        correctLabel.setText("Correct letters: " + correctLetters);
        wrongLabel.setText("Incorrect letters: " + wrongLetters);
        attemptsLabel.setText("Attempts remaining: " + (MAX_GUESSES - wrongGuesses));
    }

    private void checkGame() {
        boolean allLettersFound = true;

        for (int i = 0; i < word.length(); i++) {
            if (!correctLetters.contains(word.charAt(i))) {
                allLettersFound = false;
                break;
            }
        }

        if (allLettersFound) {
            finishGame(true);
        } else if (wrongGuesses >= MAX_GUESSES) {
            wordLabel.setText("The word was: " + word);
            finishGame(false);
        }
    }

    private void finishGame(boolean won) {
        gameOver = true;
        guessField.setEnabled(false);

        String result = "Word: " + word
            + " | Result: " + (won ? "Win" : "Loss")
            + " | Incorrect guesses: " + wrongGuesses;

        try {
            FileWriter output = new FileWriter("game_results.txt", true);
            output.write(result + System.lineSeparator());
            output.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Could not save game results.");
        }

        String message = won ? "You won!" : "You lost!";
        int choice = JOptionPane.showConfirmDialog(frame,
            message + " Play again?", "Game Over", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            startNewGame();
        } else {
            frame.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Hangman());
    }
}
