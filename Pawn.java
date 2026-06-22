public class Pawn extends Piece {
    public Pawn(boolean isWhite) {
        super(isWhite);
    }

    @Override
    public boolean isValidMove(Piece[][] board, int startRow, int startCol, int endRow, int endCol) {
        int direction = isWhite ? -1 : 1;
        int startRowForPawn = isWhite ? 6 : 1;

        int rowDiff = endRow - startRow;
        int colDiff = Math.abs(endCol - startCol);

        Piece target = board[endRow][endCol];

        // Move forward 1 square
        if (colDiff == 0 && rowDiff == direction && target == null) {
            return true;
        }

        // Move forward 2 squares from starting position
        if (
            colDiff == 0 &&
            startRow == startRowForPawn &&
            rowDiff == 2 * direction &&
            target == null &&
            board[startRow + direction][startCol] == null
        ) {
            return true;
        }

        // Capture diagonally
        if (
            colDiff == 1 &&
            rowDiff == direction &&
            target != null &&
            target.isWhite() != this.isWhite
        ) {
            return true;
        }

        return false;
    }

    @Override
    public String toString() {
        return isWhite ? "P" : "p";
    }
}