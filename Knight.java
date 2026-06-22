public class Knight extends Piece {
    public Knight(boolean isWhite) {
        super(isWhite);
    }

    @Override
    public boolean isValidMove(Piece[][] board, int startRow, int startCol, int endRow, int endCol) {
        int rowDiff = Math.abs(endRow - startRow);
        int colDiff = Math.abs(endCol - startCol);

        return rowDiff == 2 && colDiff == 1 || rowDiff == 1 && colDiff == 2;
    }

    @Override
    public String toString() {
        return isWhite ? "N" : "n";
    }
}