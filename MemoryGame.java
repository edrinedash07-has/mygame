import javax.swing.*;
import java.awt.*;
import java.util.Random;
import javax.swing.Timer;


public class MemoryGame extends JFrame {

    // ARRAYS: card faces (1D) and the buttons on the board (1D)
    String[] faces = new String[16];
    JButton[] buttons = new JButton[16];
    boolean[] matched = new boolean[16];

    int firstIndex = -1;      // index of the first flipped card (-1 = none)
    int moves = 0;
    int pairsFound = 0;
    int maxMoves = 20;
    boolean locked = false;   // stops clicks while two cards are showing

    JLabel statusLabel = new JLabel();
    JComboBox<String> levelBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});

    public MemoryGame() {
        setTitle("Memory Card Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top bar: difficulty + new game button
        JPanel top = new JPanel();
        JButton newGameBtn = new JButton("New Game");
        top.add(new JLabel("Level:"));
        top.add(levelBox);
        top.add(newGameBtn);
        add(top, BorderLayout.NORTH);

        // Board: 4x4 grid of buttons
        JPanel board = new JPanel(new GridLayout(4, 4, 5, 5));
        for (int i = 0; i < 16; i++) {            // LOOP: create the 16 buttons
            buttons[i] = new JButton("?");
            buttons[i].setFont(new Font("SansSerif", Font.BOLD, 30));
            final int index = i;
            buttons[i].addActionListener(e -> cardClicked(index));
            board.add(buttons[i]);
        }
        add(board, BorderLayout.CENTER);

        // Bottom: status
        add(statusLabel, BorderLayout.SOUTH);

        newGameBtn.addActionListener(e -> newGame());
        levelBox.addActionListener(e -> newGame());

        newGame();
        setSize(450, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Reset everything and shuffle the cards
    void newGame() {
        // SWITCH: number of allowed moves depends on the level
        String level = (String) levelBox.getSelectedItem();
        switch (level) {
            case "Easy":
                maxMoves = 20;
                break;
            case "Medium":
                maxMoves = 14;
                break;
            case "Hard":
                maxMoves = 10;
                break;
            default:
                maxMoves = 20;
                break;
        }

        // 8 pairs of symbols
        String[] symbols = {"A", "B", "C", "D", "E", "F", "G", "H"};
        for (int i = 0; i < 8; i++) {             // LOOP: fill the faces array with pairs
            faces[i * 2] = symbols[i];
            faces[i * 2 + 1] = symbols[i];
        }

        // Shuffle
        Random rand = new Random();
        for (int i = 15; i > 0; i--) {            // LOOP: shuffle
            int j = rand.nextInt(i + 1);
            String temp = faces[i];
            faces[i] = faces[j];
            faces[j] = temp;
        }

        // Reset the board
        for (int i = 0; i < 16; i++) {            // LOOP: reset buttons
            buttons[i].setText("?");
            buttons[i].setEnabled(true);
            matched[i] = false;
        }

        firstIndex = -1;
        moves = 0;
        pairsFound = 0;
        locked = false;
        updateStatus();
    }

    // Called when a card is clicked
    void cardClicked(int index) {
        // IF / ELSE IF: input validation
        if (locked) {
            return;
        } else if (matched[index]) {
            return;
        } else if (index == firstIndex) {
            return;
        }

        buttons[index].setText(faces[index]);     // show the card

        if (firstIndex == -1) {
            // first card of the turn
            firstIndex = index;
        } else {
            // second card of the turn
            moves++;
            checkMatch(firstIndex, index);
        }
    }

    void checkMatch(int a, int b) {
        // IF / ELSE: match or no match
        if (faces[a].equals(faces[b])) {
            matched[a] = true;
            matched[b] = true;
            pairsFound++;
            firstIndex = -1;
            updateStatus();
            checkEnd();
        } else {
            locked = true;
            // Timer flips the cards back after 0.8 s without freezing the window
            Timer timer = new Timer(800, e -> {
                buttons[a].setText("?");
                buttons[b].setText("?");
                firstIndex = -1;
                locked = false;
                updateStatus();
                checkEnd();
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    // IF / ELSE IF: win or lose
    void checkEnd() {
        if (pairsFound == 8) {
            JOptionPane.showMessageDialog(this, "You win in " + moves + " moves!");
            newGame();
        } else if (moves >= maxMoves) {
            JOptionPane.showMessageDialog(this, "Game over! You ran out of moves.");
            newGame();
        }
    }

    void updateStatus() {
        statusLabel.setText("  Moves: " + moves + " / " + maxMoves
                + "     Pairs: " + pairsFound + " / 8");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MemoryGame());
    }
}