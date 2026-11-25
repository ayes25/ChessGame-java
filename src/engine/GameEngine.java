package engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Bishop;
import model.Board;
import model.Color;
import model.GameStatus;
import model.Knight;
import model.Move;
import model.Piece;
import model.PieceType;
import model.Queen;
import model.Rook;

public class GameEngine {
    private Board board;
    private Color currentTurn;
    private GameStatus status;
    private final List<Piece> capturedWhite;
    private final List<Piece> capturedBlack;
    private final List<Move> moveHistory;

    public GameEngine() {
        this.capturedWhite = new ArrayList<>();
        this.capturedBlack = new ArrayList<>();
        this.moveHistory = new ArrayList<>();
        resetGame();
    }

    public void resetGame() {
        this.board = new Board();
        this.currentTurn = Color.WHITE;
        this.status = GameStatus.IN_PROGRESS;
        this.capturedWhite.clear();
        this.capturedBlack.clear();
        this.moveHistory.clear();
    }

    // Move chalane ka main method (Javeria aur Minahil isay call karengi)
    public boolean makeMove(Move move) {
        if (isGameOver() || move == null) {
            return false;
        }

        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        Piece piece = board.getPiece(fromRow, fromCol);
        if (piece == null || piece.getColor() != currentTurn) {
            return false; // Khali khana ya doosre player ka mohra
        }

        if (!MoveValidator.isValidMove(board, move)) {
            return false; // Illegal move
        }

        // 1. Agar En Passant capture ho toh baghal wala enemy pawn hatao
        if (piece.getType() == PieceType.PAWN && fromCol != toCol && board.getPiece(toRow, toCol) == null) {
            Piece enPassantPawn = board.getPiece(fromRow, toCol);
            if (enPassantPawn != null) {
                recordCapture(enPassantPawn);
                board.setPiece(fromRow, toCol, null);
            }
        }

        // 2. Normal capture record karo
        Piece target = board.getPiece(toRow, toCol);
        if (target != null) {
            recordCapture(target);
        }

        // 3. Agar Castling ho toh Rook ko bhi shift karo
        if (piece.getType() == PieceType.KING && Math.abs(toCol - fromCol) == 2) {
            int rookCol = (toCol > fromCol) ? 7 : 0;
            int newRookCol = (toCol > fromCol) ? fromCol + 1 : fromCol - 1;
            Piece rook = board.getPiece(fromRow, rookCol);
            if (rook != null) {
                rook.setMoved(true);
                board.setPiece(fromRow, newRookCol, rook);
                board.setPiece(fromRow, rookCol, null);
            }
        }

        // 4. Piece ko nayi jagah rakho
        piece.setMoved(true);
        board.setPiece(toRow, toCol, piece);
        board.setPiece(fromRow, fromCol, null);

        // 5. Agar Pawn aakhri line (row 0 ya row 7) par pahunch jaye toh Promote karo
        if (piece.getType() == PieceType.PAWN && (toRow == 0 || toRow == 7)) {
            Piece promoted = createPromotedPiece(move.getPromotionType(), piece.getColor());
            promoted.setMoved(true);
            board.setPiece(toRow, toCol, promoted);
        }

        // 6. History, turn aur game status update karo
        board.setLastMove(move);
        moveHistory.add(move);
        currentTurn = currentTurn.opposite();
        updateGameStatus();

        return true;
    }

    private Piece createPromotedPiece(PieceType type, Color color) {
        switch (type) {
            case ROOK:   return new Rook(color);
            case BISHOP: return new Bishop(color);
            case KNIGHT: return new Knight(color);
            default:     return new Queen(color);
        }
    }

    private void recordCapture(Piece captured) {
        if (captured.getColor() == Color.WHITE) {
            capturedWhite.add(captured);
        } else {
            capturedBlack.add(captured);
        }
    }

    private void updateGameStatus() {
        if (MoveValidator.isCheckmate(board, currentTurn)) {
            status = (currentTurn == Color.WHITE) ? GameStatus.BLACK_WINS : GameStatus.WHITE_WINS;
        } else if (MoveValidator.isStalemate(board, currentTurn)) {
            status = GameStatus.DRAW;
        } else if (MoveValidator.isKingInCheck(board, currentTurn)) {
            status = GameStatus.CHECK;
        } else {
            status = GameStatus.IN_PROGRESS;
        }
    }

    // Section 5 Scoring Rule: Win = 3, Draw = 1, Loss = 0
    public int getScore(Color playerColor) {
        if (status == GameStatus.WHITE_WINS) {
            return (playerColor == Color.WHITE) ? 3 : 0;
        } else if (status == GameStatus.BLACK_WINS) {
            return (playerColor == Color.BLACK) ? 3 : 0;
        } else if (status == GameStatus.DRAW) {
            return 1;
        }
        return 0;
    }

    public Color getWinner() {
        if (status == GameStatus.WHITE_WINS) return Color.WHITE;
        if (status == GameStatus.BLACK_WINS) return Color.BLACK;
        return null;
    }

    public boolean isGameOver() {
        return status == GameStatus.WHITE_WINS
                || status == GameStatus.BLACK_WINS
                || status == GameStatus.DRAW;
    }

    // API methods for Javeria (GUI) & Minahil (AI)
    public Board getBoard()               { return board; }
    public Color getCurrentTurn()         { return currentTurn; }
    public GameStatus getStatus()         { return status; }
    public List<Piece> getCapturedWhite() { return Collections.unmodifiableList(capturedWhite); }
    public List<Piece> getCapturedBlack() { return Collections.unmodifiableList(capturedBlack); }
    public List<Move> getMoveHistory()    { return Collections.unmodifiableList(moveHistory); }

    public List<Move> getLegalMoves(int row, int col) {
        Piece p = board.getPiece(row, col);
        if (p == null || p.getColor() != currentTurn || isGameOver()) {
            return Collections.emptyList();
        }
        return MoveValidator.getLegalMovesForPiece(board, row, col);
    }

    public List<Move> getAllLegalMoves() {
        if (isGameOver()) {
            return Collections.emptyList();
        }
        return MoveValidator.getAllLegalMoves(board, currentTurn);
    }
}