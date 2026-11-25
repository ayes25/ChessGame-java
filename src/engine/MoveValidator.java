package engine;

import java.util.ArrayList;
import java.util.List;
import model.Board;
import model.Color;
import model.King;
import model.Move;
import model.Piece;
import model.PieceType;

public class MoveValidator {

    // Main rule-checker: piece ka rule + apna King check mein toh nahi ja raha
    public static boolean isValidMove(Board board, Move move) {
        if (board == null || move == null) {
            return false;
        }

        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        // 1. Dono squares board ke andar hone chahiye
        if (!Board.isInside(fromRow, fromCol) || !Board.isInside(toRow, toCol)) {
            return false;
        }

        // 2. Start square par mohra hona chahiye aur jagah change honi chahiye
        Piece piece = board.getPiece(fromRow, fromCol);
        if (piece == null) {
            return false;
        }
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }

        // 3. Apne hi mohre ko capture nahi kar sakte
        Piece target = board.getPiece(toRow, toCol);
        if (target != null && target.getColor() == piece.getColor()) {
            return false;
        }

        // 4. Piece ka apna movement rule (ya King ke liye Castling) check karo
        boolean basicMoveAllowed = piece.canMove(board, move);
        if (!basicMoveAllowed && piece.getType() == PieceType.KING) {
            basicMoveAllowed = isValidCastling(board, (King) piece, move);
        }

        if (!basicMoveAllowed) {
            return false;
        }

        // 5. Move ko temporary board par chala kar dekho ke apna King safe hai ya nahi
        Board simulatedBoard = simulateMove(board, move);
        return !isKingInCheck(simulatedBoard, piece.getColor());
    }

    // Kisi aik square par khade piece ke saare legal moves (Javeria ki GUI ke liye)
    public static List<Move> getLegalMovesForPiece(Board board, int row, int col) {
        List<Move> validMoves = new ArrayList<>();
        Piece piece = board.getPiece(row, col);
        if (piece == null) {
            return validMoves;
        }

        for (int toRow = 0; toRow < 8; toRow++) {
            for (int toCol = 0; toCol < 8; toCol++) {
                Move candidate = new Move(row, col, toRow, toCol);
                if (isValidMove(board, candidate)) {
                    validMoves.add(candidate);
                }
            }
        }
        return validMoves;
    }

    // Aik player ke saare legal moves (Minahil ki AI aur Checkmate check ke liye)
    public static List<Move> getAllLegalMoves(Board board, Color color) {
        List<Move> allMoves = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board.getPiece(r, c);
                if (p != null && p.getColor() == color) {
                    allMoves.addAll(getLegalMovesForPiece(board, r, c));
                }
            }
        }
        return allMoves;
    }

    public static boolean isKingInCheck(Board board, Color kingColor) {
        int[] kingPos = board.findKing(kingColor);
        if (kingPos == null) {
            return false;
        }
        return isSquareAttacked(board, kingPos[0], kingPos[1], kingColor.opposite());
    }

    public static boolean isCheckmate(Board board, Color color) {
        return isKingInCheck(board, color) && getAllLegalMoves(board, color).isEmpty();
    }

    public static boolean isStalemate(Board board, Color color) {
        return !isKingInCheck(board, color) && getAllLegalMoves(board, color).isEmpty();
    }

    // Check karta hai ke kya 'attackerColor' ka koi mohra (targetRow, targetCol) par hamla kar sakta hai
    public static boolean isSquareAttacked(Board board, int targetRow, int targetCol, Color attackerColor) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece attacker = board.getPiece(r, c);
                if (attacker != null && attacker.getColor() == attackerColor) {
                    if (attacker.getType() == PieceType.PAWN) {
                        int dir = (attackerColor == Color.WHITE) ? -1 : 1;
                        if (targetRow - r == dir && Math.abs(targetCol - c) == 1) {
                            return true;
                        }
                    } else {
                        Move attackMove = new Move(r, c, targetRow, targetCol);
                        if (attacker.canMove(board, attackMove)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    // Castling check: King aur Rook pehle na chale hon, rasta khali ho, aur King check se na guzre
    private static boolean isValidCastling(Board board, King king, Move move) {
        if (king.hasMoved()) {
            return false;
        }

        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        if (fromRow != toRow || Math.abs(toCol - fromCol) != 2) {
            return false;
        }

        if (isKingInCheck(board, king.getColor())) {
            return false; // Check ki halat mein castling nahi ho sakti
        }

        int step = (toCol > fromCol) ? 1 : -1;
        int rookCol = (toCol > fromCol) ? 7 : 0;

        Piece rook = board.getPiece(fromRow, rookCol);
        if (rook == null || rook.getType() != PieceType.ROOK
                || rook.getColor() != king.getColor() || rook.hasMoved()) {
            return false;
        }

        // King aur Rook ke beech ke khane khali hone chahiye
        if (!board.isPathClear(fromRow, fromCol, fromRow, rookCol)) {
            return false;
        }

        // King jin khano se guzrega ya rukega, wahan attack nahi hona chahiye
        Color enemy = king.getColor().opposite();
        if (isSquareAttacked(board, fromRow, fromCol + step, enemy)
                || isSquareAttacked(board, fromRow, fromCol + 2 * step, enemy)) {
            return false;
        }

        return true;
    }

    // Copy board par move chala kar dekhta hai (real board kharab nahi hota)
    private static Board simulateMove(Board board, Move move) {
        Board copy = board.copy();
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        Piece piece = copy.getPiece(fromRow, fromCol);

        // En Passant capture simulation
        if (piece.getType() == PieceType.PAWN && fromCol != toCol && copy.getPiece(toRow, toCol) == null) {
            copy.setPiece(fromRow, toCol, null);
        }

        // Castling Rook movement simulation
        if (piece.getType() == PieceType.KING && Math.abs(toCol - fromCol) == 2) {
            int rookCol = (toCol > fromCol) ? 7 : 0;
            int newRookCol = (toCol > fromCol) ? fromCol + 1 : fromCol - 1;
            Piece rook = copy.getPiece(fromRow, rookCol);
            copy.setPiece(fromRow, newRookCol, rook);
            copy.setPiece(fromRow, rookCol, null);
        }

        copy.setPiece(toRow, toCol, piece);
        copy.setPiece(fromRow, fromCol, null);
        return copy;
    }
}