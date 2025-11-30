import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

public class TicTacToeGUI extends JFrame {

    private final JButton[][] boardButtons = new JButton[3][3];
    private final char[][] gameBoardState = new char[3][3];

    private static final char PLAYER_HUMAN = 'X';
    private static final char PLAYER_AI = 'O';

    private boolean isGameOver = false;
    private final JLabel gameStatusLabel;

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

    private void handlePlayerMove(int row, int col) {
        if (isGameOver || gameBoardState[row][col] != ' ') {
            return;
        }

        gameBoardState[row][col] = PLAYER_HUMAN;
        updateButtonUI(row, col, PLAYER_HUMAN, Color.BLUE);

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

        gameStatusLabel.setText("AI is Calculating Move...");

        Timer aiDelayTimer = new Timer(150, new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                processAITurn();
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

    private boolean isWinner(char player) {
        for (int i = 0; i < 3; i++) {
            if (gameBoardState[i][0] == player && gameBoardState[i][1] == player && gameBoardState[i][2] == player) return true;
            if (gameBoardState[0][i] == player && gameBoardState[1][i] == player && gameBoardState[2][i] == player) return true;
        }

        return (gameBoardState[0][0] == player && gameBoardState[1][1] == player && gameBoardState[2][2] == player) ||
               (gameBoardState[0][2] == player && gameBoardState[1][1] == player && gameBoardState[2][0] == player);
    }

    private void highlightWinningCells(char winner) {
        Color winColor = new Color(170, 255, 170);

        for (int i = 0; i < 3; i++) {
            if (gameBoardState[i][0] == winner && gameBoardState[i][1] == winner && gameBoardState[i][2] == winner) {
                setCellColor(i, 0, winColor); setCellColor(i, 1, winColor); setCellColor(i, 2, winColor);
            }
            if (gameBoardState[0][i] == winner && gameBoardState[1][i] == winner && gameBoardState[2][i] == winner) {
                setCellColor(0, i, winColor); setCellColor(1, i, winColor); setCellColor(2, i, winColor);
            }
        }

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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToeGUI::new);
    }

    private static class MinimaxAI {
        private static final char MAX_PLAYER = 'O';
        private static final char MIN_PLAYER = 'X';

        public static int[] findBestMove(char[][] board, char player) {
            return minimax(board, player, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        private static int[] minimax(char[][] board, char currentPlayer, int alpha, int beta) {
            if (checkWin(board, MAX_PLAYER)) return new int[]{-1, -1, 10};
            if (checkWin(board, MIN_PLAYER)) return new int[]{-1, -1, -10};
            if (isFull(board)) return new int[]{-1, -1, 0};

            int bestScore = (currentPlayer == MAX_PLAYER) ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            int bestRow = -1;
            int bestCol = -1;

            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {

                    if (board[r][c] == ' ') {
                        board[r][c] = currentPlayer;

                        int score = minimax(board, (currentPlayer == MAX_PLAYER ? MIN_PLAYER : MAX_PLAYER), alpha, beta)[2];

                        board[r][c] = ' ';

                        if (currentPlayer == MAX_PLAYER) {
                            if (score > bestScore) {
                                bestScore = score;
                                bestRow = r;
                                bestCol = c;
                            }
                            alpha = Math.max(alpha, bestScore);

                        } else {
                            if (score < bestScore) {
                                bestScore = score;
                                bestRow = r;
                                bestCol = c;
                            }
                            beta = Math.min(beta, bestScore);
                        }

                        if (beta <= alpha) {
                            return new int[]{bestRow, bestCol, bestScore};
                        }
                    }
                }
            }
            return new int[]{bestRow, bestCol, bestScore};
        }

        private static boolean checkWin(char[][] board, char p) {
            for (int i = 0; i < 3; i++) {
                if (board[i][0] == p && board[i][1] == p && board[i][2] == p) return true;
                if (board[0][i] == p && board[1][i] == p && board[2][i] == p) return true;
            }
            return (board[0][0] == p && board[1][1] == p && board[2][2] == p) ||
                   (board[0][2] == p && board[1][1] == p && board[2][0] == p);
        }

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
