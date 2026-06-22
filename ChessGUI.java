import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ChessGUI extends JFrame {
    private Board board;
    private JButton[][] buttons;

    private boolean whiteTurn;

    private int selectedRow;
    private int selectedCol;
    private boolean pieceSelected;

    private Map<String, ImageIcon> pieceImages;

    public ChessGUI() {
        board = new Board();
        buttons = new JButton[8][8];

        whiteTurn = true;
        selectedRow = -1;
        selectedCol = -1;
        pieceSelected = false;

        pieceImages = new HashMap<>();

        setTitle("Java Chess");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(8, 8));

        loadPieceImages();
        createBoardButtons();
        updateBoard();

        setVisible(true);
    }

    private void loadPieceImages() {
        pieceImages.put("K", loadImage("images/white_king.png"));
        pieceImages.put("Q", loadImage("images/white_queen.png"));
        pieceImages.put("R", loadImage("images/white_rook.png"));
        pieceImages.put("B", loadImage("images/white_bishop.png"));
        pieceImages.put("N", loadImage("images/white_knight.png"));
        pieceImages.put("P", loadImage("images/white_pawn.png"));

        pieceImages.put("k", loadImage("images/black_king.png"));
        pieceImages.put("q", loadImage("images/black_queen.png"));
        pieceImages.put("r", loadImage("images/black_rook.png"));
        pieceImages.put("b", loadImage("images/black_bishop.png"));
        pieceImages.put("n", loadImage("images/black_knight.png"));
        pieceImages.put("p", loadImage("images/black_pawn.png"));
    }

    private ImageIcon loadImage(String path) {
        ImageIcon icon = new ImageIcon(path);

        Image image = icon.getImage();
        Image scaledImage = image.getScaledInstance(60, 60, Image.SCALE_SMOOTH);

        return new ImageIcon(scaledImage);
    }

    private void createBoardButtons() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton button = new JButton();

                button.setFocusPainted(false);
                button.setBorderPainted(false);

                final int r = row;
                final int c = col;

                button.addActionListener(e -> handleSquareClick(r, c));

                buttons[row][col] = button;
                add(button);
            }
        }
    }

    private void handleSquareClick(int row, int col) {
        if (!pieceSelected) {
            Piece piece = board.getPiece(row, col);

            if (piece == null) {
                JOptionPane.showMessageDialog(this, "Select a piece first.");
                return;
            }

            if (piece.isWhite() != whiteTurn) {
                JOptionPane.showMessageDialog(this, "That is not your piece.");
                return;
            }

            selectedRow = row;
            selectedCol = col;
            pieceSelected = true;

            buttons[row][col].setBackground(Color.YELLOW);
        } else {
            boolean moved = board.movePiece(selectedRow, selectedCol, row, col, whiteTurn);

            pieceSelected = false;
            selectedRow = -1;
            selectedCol = -1;

            updateBoard();

            if (moved) {
                whiteTurn = !whiteTurn;

                if (board.isCheckmate(whiteTurn)) {
                    JOptionPane.showMessageDialog(
                        this,
                        (whiteTurn ? "White" : "Black") + " is in checkmate!\n" +
                        (whiteTurn ? "Black" : "White") + " wins!"
                    );

                    disableBoard();
                    return;
                }

                if (board.isStalemate(whiteTurn)) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Stalemate! The game is a draw."
                    );

                    disableBoard();
                    return;
                }

                if (board.isKingInCheck(whiteTurn)) {
                    JOptionPane.showMessageDialog(
                        this,
                        (whiteTurn ? "White" : "Black") + " is in check."
                    );
                }

                if (board.isFiftyMoveRuleDraw()) {
                    JOptionPane.showMessageDialog(this, "Draw by fifty-move rule.");
                    disableBoard();
                    return;
                }
            }
        }
    }

    private void updateBoard() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton button = buttons[row][col];

                Piece piece = board.getPiece(row, col);

                button.setText(null);
                button.setIcon(null);

                if (piece != null) {
                    String key = piece.toString();
                    ImageIcon icon = pieceImages.get(key);

                    if (icon != null) {
                        button.setIcon(icon);
                    } else {
                        button.setText(key);
                    }
                }

                if ((row + col) % 2 == 0) {
                    button.setBackground(new Color(240, 217, 181));
                } else {
                    button.setBackground(new Color(181, 136, 99));
                }
            }
        }

        setTitle("Java Chess - " + (whiteTurn ? "White" : "Black") + " to move");
    }

    private void disableBoard() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                buttons[row][col].setEnabled(false);
            }
        }
    }

    public static void main(String[] args) {
        new ChessGUI();
    }
}