public class Queen extends Piece {
    public Queen(boolean isWhite) {
        super(isWhite);
    }

    @Override
    public boolean isValidMove(Piece[][] board, int startRow, int startCol, int endRow, int endCol) {
        int rowDiff = Math.abs(endRow - startRow);
        int colDiff = Math.abs(endCol - startCol);

        boolean straight = startRow == endRow || startCol == endCol;
        boolean diagonal = rowDiff == colDiff;

        if (!straight && !diagonal) {
            return false;
        }

        return isPathClear(board, startRow, startCol, endRow, endCol);
    }

    private boolean isPathClear(Piece[][] board, int startRow, int startCol, int endRow, int endCol) {
        int rowStep = Integer.compare(endRow, startRow);
        int colStep = Integer.compare(endCol, startCol);

        int row = startRow + rowStep;
        int col = startCol + colStep;

        while (row != endRow || col != endCol) {
            if (board[row][col] != null) {
                return false;
            }

            row += rowStep;
            col += colStep;
        }

        return true;
    }

    @Override
    public String toString() {
        return isWhite ? "Q" : "q";
    }
}