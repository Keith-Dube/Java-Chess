public class Board {
    private Piece[][] board;
    private Move lastMove;
    private int halfMoveClock;

    @SuppressWarnings("unused")
    private int fullMoveNumber;

    public Board() {
        board = new Piece[8][8];
        lastMove = null;
        halfMoveClock = 0;
        fullMoveNumber = 1;
        initializeBoard();
    }

    public Piece getPiece(int row, int col) {
        return board[row][col];
    }

    private void promotePawnIfNeeded(int row, int col) {
        Piece piece = board[row][col];

        if (!(piece instanceof Pawn)) {
            return;
        }

        if (piece.isWhite() && row == 0) {
            board[row][col] = new Queen(true);
            board[row][col].setHasMoved(true);
        } else if (!piece.isWhite() && row == 7) {
            board[row][col] = new Queen(false);
            board[row][col].setHasMoved(true);
        }
    }

    private boolean isSquareAttacked(int row, int col, boolean byWhite) {
        for (int startRow = 0; startRow < 8; startRow++) {
            for (int startCol = 0; startCol < 8; startCol++) {
                Piece piece = board[startRow][startCol];

                if (piece != null && piece.isWhite() == byWhite) {
                    if (piece instanceof Pawn) {
                        int direction = piece.isWhite() ? -1 : 1;

                        if (startRow + direction == row && Math.abs(startCol - col) == 1) {
                            return true;
                        }
                    } else {
                        if (piece.isValidMove(board, startRow, startCol, row, col)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean isFiftyMoveRuleDraw() {
        return halfMoveClock >= 100;
    }

    private boolean isEnPassantMove(int startRow, int startCol, int endRow, int endCol) {
        Piece piece = board[startRow][startCol];

        if (!(piece instanceof Pawn)) {
            return false;
        }

        if (lastMove == null) {
            return false;
        }

        if (!(lastMove.movedPiece instanceof Pawn)) {
            return false;
        }

        if (!lastMove.wasDoublePawnMove) {
            return false;
        }

        int direction = piece.isWhite() ? -1 : 1;

        if (endRow - startRow != direction) {
            return false;
        }

        if (Math.abs(endCol - startCol) != 1) {
            return false;
        }

        if (board[endRow][endCol] != null) {
            return false;
        }

        Piece adjacentPawn = board[startRow][endCol];

        if (adjacentPawn == null) {
            return false;
        }

        if (adjacentPawn != lastMove.movedPiece) {
            return false;
        }

        if (adjacentPawn.isWhite() == piece.isWhite()) {
            return false;
        }

        return true;
    }

    private void undoCastle(int startRow, int startCol, int endRow, int endCol) {
        if (endCol == 6) {
            Piece king = board[startRow][6];
            Piece rook = board[startRow][5];

            board[startRow][4] = king;
            board[startRow][7] = rook;
            board[startRow][6] = null;
            board[startRow][5] = null;

            king.setHasMoved(false);
            rook.setHasMoved(false);
        } else if (endCol == 2) {
            Piece king = board[startRow][2];
            Piece rook = board[startRow][3];

            board[startRow][4] = king;
            board[startRow][0] = rook;
            board[startRow][2] = null;
            board[startRow][3] = null;

            king.setHasMoved(false);
            rook.setHasMoved(false);
        }
    }

    public boolean isKingInCheck(boolean whiteKing) {
        int kingRow = -1;
        int kingCol = -1;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];

                if (piece instanceof King && piece.isWhite() == whiteKing) {
                    kingRow = row;
                    kingCol = col;
                }
            }
        }

    if (kingRow == -1 || kingCol == -1) {
        return false;
    }

    return isSquareAttacked(kingRow, kingCol, !whiteKing);
}

    private void executeCastle(int startRow, int startCol, int endRow, int endCol) {
        Piece king = board[startRow][startCol];

        if (endCol == 6) {
            // King-side castle
            Piece rook = board[startRow][7];

            board[startRow][6] = king;
            board[startRow][5] = rook;
            board[startRow][4] = null;
            board[startRow][7] = null;

            king.setHasMoved(true);
            rook.setHasMoved(true);
        } else if (endCol == 2) {
            // Queen-side castle
            Piece rook = board[startRow][0];

            board[startRow][2] = king;
            board[startRow][3] = rook;
            board[startRow][4] = null;
            board[startRow][0] = null;

            king.setHasMoved(true);
            rook.setHasMoved(true);
        }
    }

    private boolean canCastle(int startRow, int startCol, int endRow, int endCol, boolean whiteTurn) {
        Piece king = board[startRow][startCol];

        if (!(king instanceof King)) {
            return false;
        }

        if (king.hasMoved()) {
            return false;
        }

        if (isKingInCheck(whiteTurn)) {
            return false;
        }

        if (startRow != endRow) {
            return false;
        }

        if (startCol != 4) {
            return false;
        }

        int rookCol;
        int direction;

        if (endCol == 6) {
            // King-side castle
            rookCol = 7;
            direction = 1;
        } else if (endCol == 2) {
            // Queen-side castle
            rookCol = 0;
            direction = -1;
        } else {
            return false;
        }

        Piece rook = board[startRow][rookCol];

        if (!(rook instanceof Rook)) {
            return false;
        }

        if (rook.isWhite() != whiteTurn || rook.hasMoved()) {
            return false;
        }

        // Squares between king and rook must be empty
        int col = startCol + direction;

        while (col != rookCol) {
            if (board[startRow][col] != null) {
                return false;
            }

            col += direction;
        }

        // King may not pass through attacked squares
        int firstKingStepCol = startCol + direction;
        int secondKingStepCol = startCol + 2 * direction;

        if (isSquareAttacked(startRow, firstKingStepCol, !whiteTurn)) {
            return false;
        }

        if (isSquareAttacked(startRow, secondKingStepCol, !whiteTurn)) {
            return false;
        }

        return true;
    }

    public boolean movePiece(int startRow, int startCol, int endRow, int endCol, boolean whiteTurn) {
        if (startRow == endRow && startCol == endCol) {
            System.out.println("You must move to a different square.");
            return false;
        }

        Piece piece = board[startRow][startCol];

        if (piece == null) {
            System.out.println("There is no piece at that position.");
            return false;
        }

        if (piece.isWhite() != whiteTurn) {
            System.out.println("That is not your piece.");
            return false;
        }

        Piece target = board[endRow][endCol];

        if (target != null && target.isWhite() == piece.isWhite()) {
            System.out.println("You cannot capture your own piece.");
            return false;
        }

        if (target instanceof King) {
            System.out.println("You cannot capture the king.");
            return false;
        }

        boolean isCastlingMove = piece instanceof King && Math.abs(endCol - startCol) == 2;
        boolean isEnPassantMove = isEnPassantMove(startRow, startCol, endRow, endCol);

        if (isCastlingMove) {
            if (!canCastle(startRow, startCol, endRow, endCol, whiteTurn)) {
                System.out.println("You cannot castle there.");
                return false;
            }

            executeCastle(startRow, startCol, endRow, endCol);

            if (isKingInCheck(whiteTurn)) {
                undoCastle(startRow, startCol, endRow, endCol);
                System.out.println("You cannot castle into check.");
                return false;
            }

            piece.setHasMoved(true);
            lastMove = new Move(startRow, startCol, endRow, endCol, piece, null, false);
            halfMoveClock++;
            if (!whiteTurn) {
                fullMoveNumber++;
            }

            return true;
        }

        if (!piece.isValidMove(board, startRow, startCol, endRow, endCol) && !isEnPassantMove) {
            System.out.println("That piece cannot move like that.");
            return false;
        }

        Piece capturedPiece = target;

        int capturedPawnRow = -1;
        int capturedPawnCol = -1;

        if (isEnPassantMove) {
            capturedPawnRow = startRow;
            capturedPawnCol = endCol;
            capturedPiece = board[capturedPawnRow][capturedPawnCol];
            board[capturedPawnRow][capturedPawnCol] = null;
        }

        boolean oldHasMoved = piece.hasMoved();

        board[endRow][endCol] = piece;
        board[startRow][startCol] = null;
        piece.setHasMoved(true);

        if (isKingInCheck(whiteTurn)) {
            board[startRow][startCol] = piece;
            board[endRow][endCol] = target;
            piece.setHasMoved(oldHasMoved);

            if (isEnPassantMove) {
                board[capturedPawnRow][capturedPawnCol] = capturedPiece;
            }

            System.out.println("You cannot leave your king in check.");
            return false;
        }

        promotePawnIfNeeded(endRow, endCol);

        boolean wasDoublePawnMove =
            piece instanceof Pawn &&
            Math.abs(endRow - startRow) == 2;

        lastMove = new Move(
            startRow,
            startCol,
            endRow,
            endCol,
            piece,
            capturedPiece,
            wasDoublePawnMove
        );

        if (piece instanceof Pawn || capturedPiece != null) {
            halfMoveClock = 0;
        } else {
            halfMoveClock++;
        }

        if (!whiteTurn) {
            fullMoveNumber++;
        }

        return true;
    }


    public boolean isCheckmate(boolean whitePlayer) {
        return isKingInCheck(whitePlayer) && !hasAnyLegalMoves(whitePlayer);
    }

    public boolean isStalemate(boolean whitePlayer) {
        return !isKingInCheck(whitePlayer) && !hasAnyLegalMoves(whitePlayer);
    }

    private boolean hasAnyLegalMoves(boolean whitePlayer) { 
        for (int startRow = 0; startRow < 8; startRow++) {
            for (int startCol = 0; startCol < 8; startCol++) {
                Piece piece = board[startRow][startCol];

                if (piece != null && piece.isWhite() == whitePlayer) {
                    for (int endRow = 0; endRow < 8; endRow++) {
                        for (int endCol = 0; endCol < 8; endCol++) {
                            if (isLegalMove(startRow, startCol, endRow, endCol, whitePlayer)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private boolean isLegalMove(int startRow, int startCol, int endRow, int endCol, boolean whitePlayer) {
        if (startRow == endRow && startCol == endCol) {
            return false;
        }

        Piece piece = board[startRow][startCol];

        if (piece == null || piece.isWhite() != whitePlayer) {
            return false;
        }

        Piece target = board[endRow][endCol];

        if (target != null && target.isWhite() == whitePlayer) {
            return false;
        }

        if (target instanceof King) {
            return false;
        }

        boolean isCastlingMove = piece instanceof King && Math.abs(endCol - startCol) == 2;
        boolean isEnPassantMove = isEnPassantMove(startRow, startCol, endRow, endCol);

        if (isCastlingMove) {
            return canCastle(startRow, startCol, endRow, endCol, whitePlayer);
        }

        if (!piece.isValidMove(board, startRow, startCol, endRow, endCol) && !isEnPassantMove) {
            return false;
        }

        Piece capturedPiece = target;

        int capturedPawnRow = -1;
        int capturedPawnCol = -1;

        if (isEnPassantMove) {
            capturedPawnRow = startRow;
            capturedPawnCol = endCol;
            capturedPiece = board[capturedPawnRow][capturedPawnCol];
            board[capturedPawnRow][capturedPawnCol] = null;
        }

        boolean oldHasMoved = piece.hasMoved();

        board[endRow][endCol] = piece;
        board[startRow][startCol] = null;
        piece.setHasMoved(true);

        boolean stillInCheck = isKingInCheck(whitePlayer);

        board[startRow][startCol] = piece;
        board[endRow][endCol] = target;
        piece.setHasMoved(oldHasMoved);

        if (isEnPassantMove) {
            board[capturedPawnRow][capturedPawnCol] = capturedPiece;
        }

        return !stillInCheck;
    }

    private void initializeBoard() {
        // Black pieces
        board[0][0] = new Rook(false);
        board[0][1] = new Knight(false);
        board[0][2] = new Bishop(false);
        board[0][3] = new Queen(false);
        board[0][4] = new King(false);
        board[0][5] = new Bishop(false);
        board[0][6] = new Knight(false);
        board[0][7] = new Rook(false);

        // Black pawns
        for (int col = 0; col < 8; col++) {
            board[1][col] = new Pawn(false);
        }

        // White pawns
        for (int col = 0; col < 8; col++) {
            board[6][col] = new Pawn(true);
        }

        // White pieces
        board[7][0] = new Rook(true);
        board[7][1] = new Knight(true);
        board[7][2] = new Bishop(true);
        board[7][3] = new Queen(true);
        board[7][4] = new King(true);
        board[7][5] = new Bishop(true);
        board[7][6] = new Knight(true);
        board[7][7] = new Rook(true);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        for (int row = 0; row < 8; row++) {
            result.append(8 - row).append(" ");

            for (int col = 0; col < 8; col++) {
                if (board[row][col] == null) {
                    result.append(". ");
                } else {
                    result.append(board[row][col]).append(" ");
                }
            }

            result.append("\n");
        }

        result.append("  a b c d e f g h");

        return result.toString();
    }
}