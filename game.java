import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 * A sophisticated Tic-Tac-Toe game featuring an AI opponent.
 * Uses a Swing GUI and implements the Minimax algorithm with Alpha-Beta Pruning.
 * Developed by AUM Research Group.
 */
public class TicTacToeGUI extends JFrame {

    private final JButton[][] boardButtons = new JButton[3][3];
    private final char[][] gameBoardState = new char[3][3];

    private static final char PLAYER_HUMAN = 'X';
    private static final char PLAYER_AI = 'O';

    private boolean isGameOver = false;
    private final JLabel gameStatusLabel;

    /**
     * Constructs the main game window and initializes the board.
     */
    public TicTacToeGUI() {
        super("Advanced Tic-Tac-Toe - Minimax AI");
        initializeFrame();
        initializeBoardState();

        JPanel gridPanel = createGridPanel();
        gameStatusLabel = createStatusLabel("Turn: " + PLAYER_HUMAN);
        JPanel controlPanel = createControlPanel();

        add(gameStatusLabel, BorderLayout.NORTH);
        add(gridPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void initializeFrame() {
        setSize(520, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void initializeBoardState() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                gameBoardState[r][c] = ' ';
            }
        }
    }

    private JPanel createGridPanel() {
        JPanel gridPanel = new JPanel(new GridLayout(3, 3, 6, 6));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        gridPanel.setBackground(new Color(30, 30, 30));

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                JButton button = createBoardButton(r, c);
                boardButtons[r][c] = button;
                gridPanel.add(button);
            }
        }
        return gridPanel;
    }

    private JButton createBoardButton(final int row, final int col) {
        JButton button = new JButton();
        button.setFont(new Font("Monospaced", Font.BOLD, 55));
        button.setBackground(new Color(240, 240, 240));
        button.setFocusPainted(false);
        button.addActionListener(e -> handlePlayerMove(row, col));
        return button;
    }

    private JLabel createStatusLabel(String initialText) {
        JLabel label = new JLabel(initialText, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setForeground(new Color(20, 20, 20));
        label.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        return label;
    }

    private JPanel createControlPanel() {
        JButton resetButton = new JButton("Start New Game");
        resetButton.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        resetButton.setBackground(new Color(60, 60, 255));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusPainted(false);
        resetButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        resetButton.addActionListener(e -> resetGame());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(resetButton);
        return bottomPanel;
    }

    /**
     * Handles the human player's turn.
     */
    private void handlePlayerMove(int row, int col) {
        if (isGameOver || gameBoardState[row][col] != ' ') {
            return;
        }

        // 1. Player move
        gameBoardState[row][col] = PLAYER_HUMAN;
        updateButtonUI(row, col, PLAYER_HUMAN, Color.BLUE);

        // 2. Check for game end
        if (isWinner(PLAYER_HUMAN)) {
            gameStatusLabel.setText("Victory! You Win!");
            highlightWinningCells(PLAYER_HUMAN);
            isGameOver = true;
            return;
        }

        if (isBoardFull()) {
            gameStatusLabel.setText("Draw Game!");
            isGameOver = true;
            return;
        }

        // 3. Initiate AI turn
        gameStatusLabel.setText("AI is Calculating Move...");

        // Use a Swing Timer for a slight delay to simulate "thinking"
        Timer aiDelayTimer = new Timer(150, new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                processAITurn();
                // Check for game end after AI move
                if (isWinner(PLAYER_AI)) {
                    gameStatusLabel.setText("AI Wins!");
                    highlightWinningCells(PLAYER_AI);
                    isGameOver = true;
                } else if (isBoardFull()) {
                    gameStatusLabel.setText("Draw Game!");
                    isGameOver = true;
                } else {
                    gameStatusLabel.setText("Turn: " + PLAYER_HUMAN);
                }
            }
        });
        aiDelayTimer.setRepeats(false);
        aiDelayTimer.start();
    }

    /**
     * Executes the AI's move using the Minimax algorithm.
     */
    private void processAITurn() {
        int[] bestMove = MinimaxAI.findBestMove(gameBoardState, PLAYER_AI);
        int r = bestMove[0];
        int c = bestMove[1];

        if (r != -1 && c != -1) {
            gameBoardState[r][c] = PLAYER_AI;
            updateButtonUI(r, c, PLAYER_AI, Color.RED);
        }
    }

    private void updateButtonUI(int r, int c, char player, Color color) {
        boardButtons[r][c].setText(String.valueOf(player));
        boardButtons[r][c].setForeground(color);
    }

    /**
     * Checks if a player has won the game.
     */
    private boolean isWinner(char player) {
        // Check rows and columns
        for (int i = 0; i < 3; i++) {
            if (gameBoardState[i][0] == player && gameBoardState[i][1] == player && gameBoardState[i][2] == player) return true;
            if (gameBoardState[0][i] == player && gameBoardState[1][i] == player && gameBoardState[2][i] == player) return true;
        }

        // Check diagonals
        return (gameBoardState[0][0] == player && gameBoardState[1][1] == player && gameBoardState[2][2] == player) ||
               (gameBoardState[0][2] == player && gameBoardState[1][1] == player && gameBoardState[2][0] == player);
    }

    /**
     * Visually highlights the cells that form the winning line.
     */
    private void highlightWinningCells(char winner) {
        Color winColor = new Color(170, 255, 170); // Light Green

        // Check rows and columns
        for (int i = 0; i < 3; i++) {
            if (gameBoardState[i][0] == winner && gameBoardState[i][1] == winner && gameBoardState[i][2] == winner) {
                setCellColor(i, 0, winColor); setCellColor(i, 1, winColor); setCellColor(i, 2, winColor);
            }
            if (gameBoardState[0][i] == winner && gameBoardState[1][i] == winner && gameBoardState[2][i] == winner) {
                setCellColor(0, i, winColor); setCellColor(1, i, winColor); setCellColor(2, i, winColor);
            }
        }

        // Check diagonals
        if (gameBoardState[0][0] == winner && gameBoardState[1][1] == winner && gameBoardState[2][2] == winner) {
            setCellColor(0, 0, winColor); setCellColor(1, 1, winColor); setCellColor(2, 2, winColor);
        }
        if (gameBoardState[0][2] == winner && gameBoardState[1][1] == winner && gameBoardState[2][0] == winner) {
            setCellColor(0, 2, winColor); setCellColor(1, 1, winColor); setCellColor(2, 0, winColor);
        }
    }

    private void setCellColor(int r, int c, Color color) {
        boardButtons[r][c].setBackground(color);
    }

    /**
     * Checks if the board is completely filled.
     */
    private boolean isBoardFull() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (gameBoardState[r][c] == ' ') {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Resets the game to its initial state.
     */
    private void resetGame() {
        isGameOver = false;
        gameStatusLabel.setText("Turn: " + PLAYER_HUMAN);

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                gameBoardState[r][c] = ' ';
                boardButtons[r][c].setText("");
                boardButtons[r][c].setBackground(new Color(240, 240, 240));
            }
        }
    }

    /**
     * Main method to start the application.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToeGUI::new);
    }

    /**
     * Inner class encapsulating the Minimax algorithm with Alpha-Beta Pruning.
     */
    private static class MinimaxAI {
        private static final char MAX_PLAYER = 'O'; // AI
        private static final char MIN_PLAYER = 'X'; // Human

        /**
         * Initiates the search for the optimal move.
         * Returns an array: [row, col, score]. We only care about row and col.
         */
        public static int[] findBestMove(char[][] board, char player) {
            return minimax(board, player, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        /**
         * The core Minimax algorithm with Alpha-Beta Pruning.
         * Scores: +10 for MAX win, -10 for MIN win, 0 for draw.
         * The move selection is done recursively.
         */
        private static int[] minimax(char[][] board, char currentPlayer, int alpha, int beta) {
            // Check for terminal states and return a score
            if (checkWin(board, MAX_PLAYER)) return new int[]{-1, -1, 10};
            if (checkWin(board, MIN_PLAYER)) return new int[]{-1, -1, -10};
            if (isFull(board)) return new int[]{-1, -1, 0};

            int bestScore = (currentPlayer == MAX_PLAYER) ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            int bestRow = -1;
            int bestCol = -1;

            // Iterate over all possible moves
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {

                    if (board[r][c] == ' ') {
                        // Make the move
                        board[r][c] = currentPlayer;

                        int score = minimax(board, (currentPlayer == MAX_PLAYER ? MIN_PLAYER : MAX_PLAYER), alpha, beta)[2];

                        // Undo the move
                        board[r][c] = ' ';

                        if (currentPlayer == MAX_PLAYER) {
                            // MAXIMIZER: Find the move with the highest score
                            if (score > bestScore) {
                                bestScore = score;
                                bestRow = r;
                                bestCol = c;
                            }
                            // Alpha-Beta Pruning for MAX
                            alpha = Math.max(alpha, bestScore);

                        } else {
                            // MINIMIZER: Find the move with the lowest score
                            if (score < bestScore) {
                                bestScore = score;
                                bestRow = r;
                                bestCol = c;
                            }
                            // Alpha-Beta Pruning for MIN
                            beta = Math.min(beta, bestScore);
                        }

                        // Pruning: Stop searching this branch
                        if (beta <= alpha) {
                            return new int[]{bestRow, bestCol, bestScore};
                        }
                    }
                }
            }
            return new int[]{bestRow, bestCol, bestScore};
        }

        /**
         * Helper to check for a win on a given board state.
         */
        private static boolean checkWin(char[][] board, char p) {
            // Check rows and columns
            for (int i = 0; i < 3; i++) {
                if (board[i][0] == p && board[i][1] == p && board[i][2] == p) return true;
                if (board[0][i] == p && board[1][i] == p && board[2][i] == p) return true;
            }
            // Check diagonals
            return (board[0][0] == p && board[1][1] == p && board[2][2] == p) ||
                   (board[0][2] == p && board[1][1] == p && board[2][0] == p);
        }

        /**
         * Helper to check if the board is full.
         */
        private static boolean isFull(char[][] board) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c] == ' ') return false;
                }
            }
            return true;
        }
    }
}
