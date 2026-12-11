
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Arrays;

public class TicTac extends JFrame {

    private char[][] board = new char[3][3];

    private char currentPlayer = 'X';

    private boolean gameOver = false;
    private boolean singlePlayer = true;

    private int xScore = 0;
    private int oScore = 0;
    private int drawScore = 0;

    private int[] winningCells = null;

    private JLabel statusLabel;
    private JLabel xScoreLabel;
    private JLabel oScoreLabel;
    private JLabel drawLabel;
    private JButton modeButton;

    private BoardPanel boardPanel;

    // COLORS
    private final Color BG = new Color(13, 18, 32);
    private final Color PANEL = new Color(24, 32, 52);
    private final Color CELL = new Color(32, 43, 67);
    private final Color X_COLOR = new Color(65, 160, 255);
    private final Color O_COLOR = new Color(255, 100, 145);
    private final Color ACCENT = new Color(120, 100, 255);
    private final Color TEXT = new Color(235, 240, 255);

    public TicTac() {

        setTitle("TIC TAC TOE");
        setSize(650, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(15, 15));

        initializeBoard();
        createInterface();

        setVisible(true);
    }

    // INITIALIZE EMPTY BOARD
    private void initializeBoard() {

        for (int i = 0; i < 3; i++) {
            Arrays.fill(board[i], ' ');
        }
    }

    // CREATE INTERFACE
    private void createInterface() {

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(BG);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        header.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 5, 20)
        );

        JLabel title = new JLabel("TIC TAC TOE");

        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("THE ULTIMATE BATTLE");

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(145, 160, 190));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // CENTER PANEL
        JPanel center = new JPanel(new BorderLayout(10, 15));
        center.setBackground(BG);

        center.setBorder(
            BorderFactory.createEmptyBorder(5, 25, 5, 25)
        );

        // SCOREBOARD
        JPanel scoreboard = new JPanel(new GridLayout(1, 3, 10, 0));
        scoreboard.setBackground(BG);
        scoreboard.add(createScoreLabel("PLAYER X", "0", X_COLOR));
        scoreboard.add(createScoreLabel("PLAYER O", "0", O_COLOR));
        scoreboard.add(createScoreLabel("DRAWS", "0", Color.YELLOW));
        center.add(scoreboard, BorderLayout.NORTH);

        // GAME BOARD
        boardPanel = new BoardPanel();

        center.add(boardPanel, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        // BOTTOM PANEL
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(BG);

        bottom.setBorder(
            BorderFactory.createEmptyBorder(5, 25, 20, 25)
        );

        statusLabel = new JLabel("PLAYER X'S TURN");

        statusLabel.setFont(new Font("Arial", Font.BOLD, 19));
        statusLabel.setForeground(X_COLOR);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 10, 0));
        buttons.setBackground(BG);

        JButton restart = createButton("NEW ROUND");
        modeButton = createButton("VS COMPUTER");
        JButton reset = createButton("RESET SCORES");

        restart.addActionListener(e -> newRound());

        modeButton.addActionListener(e -> changeMode());

        reset.addActionListener(e -> resetScores());

        buttons.add(restart);
        buttons.add(modeButton);
        buttons.add(reset);

        bottom.add(statusLabel);
        bottom.add(Box.createVerticalStrut(18));
        bottom.add(buttons);

        add(bottom, BorderLayout.SOUTH);
    }

    // CREATE SCORE LABEL
    private JPanel createScoreLabel(
        String name, String score, Color color
    ) {

        JPanel panel = new JPanel(new GridLayout(2, 1));

        panel.setBackground(PANEL);
        panel.setBorder(
            BorderFactory.createEmptyBorder(10, 5, 10, 5)
        );

        JLabel nameLabel = new JLabel(name, SwingConstants.CENTER);
        JLabel scoreLabel = new JLabel(score, SwingConstants.CENTER);

        nameLabel.setForeground(new Color(160, 175, 205));
        nameLabel.setFont(new Font("Arial", Font.BOLD, 12));

        scoreLabel.setForeground(color);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 25));

        panel.add(nameLabel);
        panel.add(scoreLabel);

        // Return panel and keep score label accessible
        if (name.equals("PLAYER X")) {
            xScoreLabel = scoreLabel;
        } else if (name.equals("PLAYER O")) {
            oScoreLabel = scoreLabel;
        } else {
            drawLabel = scoreLabel;
        }

        return panel;
    }

    // CREATE BUTTON
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);

        button.setFocusPainted(false);
        button.setBorder(
            BorderFactory.createEmptyBorder(14, 5, 14, 5)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // HANDLE PLAYER MOVE
    private void makeMove(int row, int col) {

        if (gameOver || board[row][col] != ' ') {
            return;
        }

        if (singlePlayer && currentPlayer == 'O') {
            return;
        }

        board[row][col] = currentPlayer;

        checkGame();

        if (gameOver) {
            boardPanel.repaint();
            return;
        }

        currentPlayer = currentPlayer == 'X' ? 'O' : 'X';

        updateStatus();
        boardPanel.repaint();

        // COMPUTER TURN
        if (singlePlayer && currentPlayer == 'O' && !gameOver) {

            SwingUtilities.invokeLater(() -> computerMove());
        }
    }

    // COMPUTER AI
    private void computerMove() {

        if (gameOver) {
            return;
        }

        int bestScore = Integer.MIN_VALUE;
        int bestRow = -1;
        int bestCol = -1;

        for (int i = 0; i < 3; i++) {

            for (int j = 0; j < 3; j++) {

                if (board[i][j] == ' ') {

                    board[i][j] = 'O';

                    int score = minimax(false);

                    board[i][j] = ' ';

                    if (score > bestScore) {

                        bestScore = score;
                        bestRow = i;
                        bestCol = j;
                    }
                }
            }
        }

        if (bestRow != -1) {

            board[bestRow][bestCol] = 'O';

            checkGame();

            if (!gameOver) {
                currentPlayer = 'X';
                updateStatus();
            }

            boardPanel.repaint();
        }
    }

    // MINIMAX ALGORITHM
    private int minimax(boolean isMaximizing) {

        char winner = getWinner();

        if (winner == 'O') return 10;
        if (winner == 'X') return -10;
        if (isFull()) return 0;

        if (isMaximizing) {

            int best = Integer.MIN_VALUE;

            for (int i = 0; i < 3; i++) {

                for (int j = 0; j < 3; j++) {

                    if (board[i][j] == ' ') {

                        board[i][j] = 'O';

                        best = Math.max(
                            best, minimax(false)
                        );

                        board[i][j] = ' ';
                    }
                }
            }

            return best;

        } else {

            int best = Integer.MAX_VALUE;

            for (int i = 0; i < 3; i++) {

                for (int j = 0; j < 3; j++) {

                    if (board[i][j] == ' ') {

                        board[i][j] = 'X';

                        best = Math.min(
                            best, minimax(true)
                        );

                        board[i][j] = ' ';
                    }
                }
            }

            return best;
        }
    }

    // CHECK WINNER
    private char getWinner() {

        for (int i = 0; i < 3; i++) {

            if (board[i][0] != ' ' &&
                board[i][0] == board[i][1] &&
                board[i][1] == board[i][2]) {

                return board[i][0];
            }

            if (board[0][i] != ' ' &&
                board[0][i] == board[1][i] &&
                board[1][i] == board[2][i]) {

                return board[0][i];
            }
        }

        if (board[0][0] != ' ' &&
            board[0][0] == board[1][1] &&
            board[1][1] == board[2][2]) {

            return board[0][0];
        }

        if (board[0][2] != ' ' &&
            board[0][2] == board[1][1] &&
            board[1][1] == board[2][0]) {

            return board[0][2];
        }

        return ' ';
    }

    // FIND WINNING LINE
    private void findWinningCells() {

        for (int i = 0; i < 3; i++) {

            if (board[i][0] != ' ' &&
                board[i][0] == board[i][1] &&
                board[i][1] == board[i][2]) {

                winningCells = new int[]{
                    i * 3, i * 3 + 1, i * 3 + 2
                };
                return;
            }

            if (board[0][i] != ' ' &&
                board[0][i] == board[1][i] &&
                board[1][i] == board[2][i]) {

                winningCells = new int[]{
                    i, 3 + i, 6 + i
                };
                return;
            }
        }

        if (board[0][0] != ' ' &&
            board[0][0] == board[1][1] &&
            board[1][1] == board[2][2]) {

            winningCells = new int[]{0, 4, 8};
            return;
        }

        if (board[0][2] != ' ' &&
            board[0][2] == board[1][1] &&
            board[1][1] == board[2][0]) {

            winningCells = new int[]{2, 4, 6};
        }
    }

    // CHECK IF BOARD IS FULL
    private boolean isFull() {

        for (int i = 0; i < 3; i++) {

            for (int j = 0; j < 3; j++) {

                if (board[i][j] == ' ') {
                    return false;
                }
            }
        }

        return true;
    }

    // CHECK GAME RESULT
    private void checkGame() {

        char winner = getWinner();

        if (winner != ' ') {

            gameOver = true;

            findWinningCells();

            if (winner == 'X') {

                xScore++;
                statusLabel.setText("PLAYER X WINS!");

                statusLabel.setForeground(X_COLOR);

            } else {

                oScore++;

                statusLabel.setText(
                    singlePlayer ? "COMPUTER WINS!" : "PLAYER O WINS!"
                );

                statusLabel.setForeground(O_COLOR);
            }

            updateScores();

        } else if (isFull()) {

            gameOver = true;
            drawScore++;

            statusLabel.setText("IT'S A DRAW!");

            statusLabel.setForeground(Color.YELLOW);

            updateScores();
        }
    }

    // UPDATE SCOREBOARD
    private void updateScores() {

        xScoreLabel.setText(String.valueOf(xScore));
        oScoreLabel.setText(String.valueOf(oScore));
        drawLabel.setText(String.valueOf(drawScore));
    }

    // UPDATE STATUS
    private void updateStatus() {

        if (currentPlayer == 'X') {

            statusLabel.setText("PLAYER X'S TURN");
            statusLabel.setForeground(X_COLOR);

        } else if (singlePlayer) {

            statusLabel.setText("COMPUTER'S TURN");
            statusLabel.setForeground(O_COLOR);

        } else {

            statusLabel.setText("PLAYER O'S TURN");
            statusLabel.setForeground(O_COLOR);
        }
    }

    // NEW ROUND
    private void newRound() {

        initializeBoard();

        currentPlayer = 'X';
        gameOver = false;
        winningCells = null;

        statusLabel.setText("PLAYER X'S TURN");
        statusLabel.setForeground(X_COLOR);

        boardPanel.repaint();
    }

    // CHANGE GAME MODE
    private void changeMode() {

        singlePlayer = !singlePlayer;

        modeButton.setText(
            singlePlayer ? "VS COMPUTER" : "2 PLAYERS"
        );

        resetScores();
        newRound();
    }

    // RESET SCORES
    private void resetScores() {

        xScore = 0;
        oScore = 0;
        drawScore = 0;

        updateScores();
    }

    // CUSTOM GRAPHICS PANEL
    class BoardPanel extends JPanel {

        private int hoverRow = -1;
        private int hoverCol = -1;

        BoardPanel() {

            setBackground(BG);
            setPreferredSize(new Dimension(560, 500));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    int cellW = getWidth() / 3;
                    int cellH = getHeight() / 3;

                    int col = e.getX() / cellW;
                    int row = e.getY() / cellH;

                    if (row >= 0 && row < 3 &&
                        col >= 0 && col < 3) {

                        makeMove(row, col);
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {

                @Override
                public void mouseMoved(MouseEvent e) {

                    hoverCol = e.getX() / (getWidth() / 3);
                    hoverRow = e.getY() / (getHeight() / 3);

                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();

            int gap = 14;
            int margin = 10;

            int cellW = (w - 2 * margin - 2 * gap) / 3;
            int cellH = (h - 2 * margin - 2 * gap) / 3;

            for (int i = 0; i < 3; i++) {

                for (int j = 0; j < 3; j++) {

                    int x = margin + j * (cellW + gap);
                    int y = margin + i * (cellH + gap);

                    boolean hover =
                        i == hoverRow && j == hoverCol &&
                        !gameOver && board[i][j] == ' ' &&
                        (!singlePlayer || currentPlayer == 'X');

                    // CELL BACKGROUND
                    g2.setColor(new Color(0, 0, 0, 70));

                    g2.fillRoundRect(
                        x + 3, y + 5,
                        cellW, cellH, 25, 25
                    );

                    if (hover) {
                        g2.setColor(new Color(48, 65, 100));
                    } else {
                        g2.setColor(CELL);
                    }

                    g2.fillRoundRect(
                        x, y, cellW, cellH, 25, 25
                    );

                    // DRAW X
                    if (board[i][j] == 'X') {

                        g2.setColor(X_COLOR);
                        g2.setStroke(
                            new BasicStroke(
                                12, BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND
                            )
                        );

                        int p = 38;

                        g2.drawLine(
                            x + p, y + p,
                            x + cellW - p, y + cellH - p
                        );

                        g2.drawLine(
                            x + cellW - p, y + p,
                            x + p, y + cellH - p
                        );
                    }

                    // DRAW O
                    else if (board[i][j] == 'O') {

                        g2.setColor(O_COLOR);

                        g2.setStroke(
                            new BasicStroke(11)
                        );

                        int p = 37;

                        g2.drawOval(
                            x + p, y + p,
                            cellW - 2 * p,
                            cellH - 2 * p
                        );
                    }
                }
            }

            // WINNING LINE
            if (winningCells != null) {

                int first = winningCells[0];
                int last = winningCells[2];

                int x1 = margin + (first % 3) * (cellW + gap)
                    + cellW / 2;

                int y1 = margin + (first / 3) * (cellH + gap)
                    + cellH / 2;

                int x2 = margin + (last % 3) * (cellW + gap)
                    + cellW / 2;

                int y2 = margin + (last / 3) * (cellH + gap)
                    + cellH / 2;

                g2.setColor(new Color(255, 220, 90));

                g2.setStroke(
                    new BasicStroke(7, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND)
                );

                g2.drawLine(x1, y1, x2, y2);
            }

            g2.dispose();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new TicTac());
    }
}
