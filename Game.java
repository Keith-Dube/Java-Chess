import java.util.Scanner;

public class Game {
    public static void main(String[] args) {
        Board board = new Board();
        Scanner scanner = new Scanner(System.in);

        boolean whiteTurn = true;

        while (true) {
            System.out.println(board);
            System.out.print(whiteTurn ? "White move: " : "Black move: ");

            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("quit")) {
                System.out.println("Game ended.");
                break;
            }

            String[] parts = input.split("\\s+");

            if (parts.length != 2 || !isValidPosition(parts[0]) || !isValidPosition(parts[1])) {
                System.out.println("Invalid input. Use format like: e2 e4");
                continue;
            }

            int startRow = 8 - Character.getNumericValue(parts[0].charAt(1));
            int startCol = parts[0].charAt(0) - 'a';

            int endRow = 8 - Character.getNumericValue(parts[1].charAt(1));
            int endCol = parts[1].charAt(0) - 'a';

            boolean moved = board.movePiece(startRow, startCol, endRow, endCol, whiteTurn);

            if (moved) {
                whiteTurn = !whiteTurn;

                if (board.isCheckmate(whiteTurn)) {
                    System.out.println(board);
                    System.out.println((whiteTurn ? "White" : "Black") + " is in checkmate!");
                    System.out.println((whiteTurn ? "Black" : "White") + " wins!");
                    break;
                }

                if (board.isStalemate(whiteTurn)) {
                    System.out.println(board);
                    System.out.println("Stalemate! The game is a draw.");
                    break;
                }

                if (board.isKingInCheck(whiteTurn)) {
                    System.out.println((whiteTurn ? "White" : "Black") + " is in check.");
                }

                if (board.isFiftyMoveRuleDraw()) {
                    System.out.println("Draw by fifty-move rule.");
                    break;
                }
            }
        }

        scanner.close();
    }

    private static boolean isValidPosition(String position) {
        if (position.length() != 2) {
            return false;
        }

        char file = position.charAt(0);
        char rank = position.charAt(1);

        return file >= 'a' && file <= 'h' && rank >= '1' && rank <= '8';
    }
}