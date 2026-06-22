public class Move {
    public int startRow;
    public int startCol;
    public int endRow;
    public int endCol;
    public Piece movedPiece;
    public Piece capturedPiece;
    public boolean wasDoublePawnMove;

    public Move(
        int startRow,
        int startCol,
        int endRow,
        int endCol,
        Piece movedPiece,
        Piece capturedPiece,
        boolean wasDoublePawnMove
    ) {
        this.startRow = startRow;
        this.startCol = startCol;
        this.endRow = endRow;
        this.endCol = endCol;
        this.movedPiece = movedPiece;
        this.capturedPiece = capturedPiece;
        this.wasDoublePawnMove = wasDoublePawnMove;
    }
}