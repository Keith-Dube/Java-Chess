public abstract class Piece {
    protected boolean isWhite;
    protected boolean hasMoved;

    public Piece(boolean isWhite) {
        this.isWhite = isWhite;
        this.hasMoved = false;
    }

    public boolean isWhite() {
        return isWhite;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    public abstract boolean isValidMove(
        Piece[][] board,
        int startRow,
        int startCol,
        int endRow,
        int endCol
    );
}