import javax.swing.*;
import java.awt.*;
import java.util.*;


public class MemoryGame extends JFrame {

    
    private static final String[] SYMBOLS = {
        "\u2660", "\u2665", "\u2666", "\u2663", "\u2605", "\u263A",
        "\u266B", "\u2600", "\u2602", "\u2708", "\u2622", "\u262E"
    };

    // ----- Game state -----
    private int rows = 4;
    private int cols = 4;
    private int maxMoves = 20;        // lives for the chosen difficulty
    private int moves = 0;
    private int matchesFound = 0;
    private int totalPairs = 8;
    private String difficulty = "Easy";

    private String[] deck;            // 1D array: shuffled card faces
    private JButton[][] cards;        // 2D array: the board
    private boolean[][] matched;      // 2D array: matched flags

    // 1D array: best (lowest) moves per difficulty: Easy, Medium, Hard
    private int[] bestScores = {0, 0, 0};

    private JButton first = null;     // first flipped card
    private JButton second = null;    // second flipped card
    private int firstR, firstC, secondR, secondC;
    private boolean locked = false;   // blocks clicks while mismatched cards are showing

    // ----- GUI components -----
    private final JPanel boardPanel = new JPanel();
    private final JLabel movesLabel = new JLabel();
    private final JLabel pairsLabel = new JLabel();
    private final JLabel bestLabel = new JLabel();
    private final JComboBox<String> difficultyBox =
            new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});

    public MemoryGame() {
        super("Memory Card Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Top control bar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        top.setBackground(new Color(30, 40, 60));
        JLabel diffText = new JLabel("Difficulty:");
        diffText.setForeground(Color.WHITE);
        JButton newGame = new JButton("New Game");
        top.add(diffText);
        top.add(difficultyBox);
        top.add(newGame);
        add(top, BorderLayout.NORTH);

        // Bottom status bar
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 8));
        bottom.setBackground(new Color(30, 40, 60));
        for (JLabel l : new JLabel[]{movesLabel, pairsLabel, bestLabel}) {
            l.setForeground(Color.WHITE);
            l.setFont(new Font("SansSerif", Font.BOLD, 14));
            bottom.add(l);
        }
        add(bottom, BorderLayout.SOUTH);

        boardPanel.setBackground(new Color(20, 28, 45));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(boardPanel, BorderLayout.CENTER);

        // Event listeners
        newGame.addActionListener(e -> startNewGame());
        difficultyBox.addActionListener(e -> startNewGame());

        startNewGame();

        setSize(560, 640);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ------------------------------------------------------------------
    // switch: choose board size and move limit based on difficulty
    // ------------------------------------------------------------------
    private void applyDifficulty() {
        difficulty = (String) difficultyBox.getSelectedItem();
        switch (difficulty) {
            case "Easy":
                rows = 4; cols = 4; maxMoves = 20;
                break;
            case "Medium":
                rows = 4; cols = 5; maxMoves = 24;
                break;
            case "Hard":
                rows = 5; cols = 6; maxMoves = 30;
                break;
            default:
                rows = 4; cols = 4; maxMoves = 20;
                break;
        }
        totalPairs = (rows * cols) / 2;
    }

    // Returns index into bestScores[] for current difficulty (switch again)
    private int difficultyIndex() {
        switch (difficulty) {
            case "Easy":   return 0;
            case "Medium": return 1;
            case "Hard":   return 2;
            default:       return 0;
        }
    }

    // ------------------------------------------------------------------
    // Build/reset the board using loops and arrays
    // ------------------------------------------------------------------
    private void startNewGame() {
        applyDifficulty();
        moves = 0;
        matchesFound = 0;
        first = null;
        second = null;
        locked = false;

        // Build deck: two of each symbol (for loop)
        deck = new String[rows * cols];
        for (int i = 0; i < totalPairs; i++) {
            deck[i * 2] = SYMBOLS[i];
            deck[i * 2 + 1] = SYMBOLS[i];
        }

        // Fisher-Yates shuffle (for loop, runs once, no GUI freeze)
        Random rand = new Random();
        for (int i = deck.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            String temp = deck[i];
            deck[i] = deck[j];
            deck[j] = temp;
        }

        // Rebuild the 2D button grid (nested for loops)
        boardPanel.removeAll();
        boardPanel.setLayout(new GridLayout(rows, cols, 8, 8));
        cards = new JButton[rows][cols];
        matched = new boolean[rows][cols];

        int index = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                JButton btn = new JButton("?");
                btn.setFont(new Font("SansSerif", Font.BOLD, 34));
                btn.setFocusPainted(false);
                btn.setBackground(new Color(70, 110, 180));
                btn.setForeground(Color.WHITE);
                btn.putClientProperty("face", deck[index]);
                index++;

                final int row = r;
                final int col = c;
                btn.addActionListener(e -> flipCard(row, col));

                cards[r][c] = btn;
                matched[r][c] = false;
                boardPanel.add(btn);
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();
        updateLabels();
    }

    // ------------------------------------------------------------------
    // Handle a card click: if / else if / else decisions
    // ------------------------------------------------------------------
    private void flipCard(int r, int c) {
        JButton btn = cards[r][c];

        // Input validation
        if (locked) {
            return;
        } else if (matched[r][c]) {
            return;
        } else if (btn == first) {
            return; // same card clicked twice
        }

        // Reveal the card
        btn.setText((String) btn.getClientProperty("face"));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(30, 40, 60));

        if (first == null) {
            first = btn;
            firstR = r;
            firstC = c;
        } else {
            second = btn;
            secondR = r;
            secondC = c;
            moves++;
            locked = true;
            checkMatch();
            updateLabels();
        }
    }

    private void checkMatch() {
        String a = (String) first.getClientProperty("face");
        String b = (String) second.getClientProperty("face");

        if (a.equals(b)) {
            // Match found
            matched[firstR][firstC] = true;
            matched[secondR][secondC] = true;
            first.setBackground(new Color(90, 200, 120));
            second.setBackground(new Color(90, 200, 120));
            matchesFound++;
            first = null;
            second = null;
            locked = false;
            evaluateGame();
        } else {
            // No match: flip back after a short delay using a Swing Timer
            // (a Timer keeps the GUI thread responsive; no Thread.sleep)
            javax.swing.Timer timer = new javax.swing.Timer(800, e -> {
                first.setText("?");
                second.setText("?");
                first.setBackground(new Color(70, 110, 180));
                second.setBackground(new Color(70, 110, 180));
                first.setForeground(Color.WHITE);
                second.setForeground(Color.WHITE);
                first = null;
                second = null;
                locked = false;
                evaluateGame();
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    // ------------------------------------------------------------------
    // Win / lose evaluation (if / else if / else)
    // ------------------------------------------------------------------
    private void evaluateGame() {
        if (matchesFound == totalPairs) {
            int idx = difficultyIndex();
            String extra = "";
            if (bestScores[idx] == 0 || moves < bestScores[idx]) {
                bestScores[idx] = moves;
                extra = "\nNew best score!";
            }
            updateLabels();

            String rating;
            if (moves <= totalPairs + 2) {
                rating = "Perfect memory!";
            } else if (moves <= totalPairs * 2) {
                rating = "Great job!";
            } else {
                rating = "Well done!";
            }

            int choice = JOptionPane.showConfirmDialog(this,
                    "You win!  Moves: " + moves + "\n" + rating + extra + "\n\nPlay again?",
                    "Congratulations", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                startNewGame();
            }
        } else if (moves >= maxMoves) {
            revealAll();
            int choice = JOptionPane.showConfirmDialog(this,
                    "Out of moves! You found " + matchesFound + " of " + totalPairs
                            + " pairs.\n\nTry again?",
                    "Game Over", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                startNewGame();
            }
        }
        // else: game continues
    }

    // Show every card after losing (nested loops over 2D array)
    private void revealAll() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cards[r][c].setText((String) cards[r][c].getClientProperty("face"));
                cards[r][c].setEnabled(false);
            }
        }
        locked = true;
    }

    private void updateLabels() {
        movesLabel.setText("Moves: " + moves + " / " + maxMoves);
        pairsLabel.setText("Pairs: " + matchesFound + " / " + totalPairs);
        int best = bestScores[difficultyIndex()];
        bestLabel.setText("Best: " + (best == 0 ? "-" : String.valueOf(best)));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MemoryGame::new);
    }
}
