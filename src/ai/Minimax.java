
package ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import engine.MoveValidator;
import model.Board;
import model.Color;
import model.Move;
import model.Piece;
import model.PieceType;

public class Minimax {

    private static final int MATE_SCORE = 100000;
    private static final int INF = 1000000;
    private static final int QUIESCENCE_DEPTH = 6;

    private static final int EXACT = 0;
    private static final int LOWER_BOUND = 1;
    private static final int UPPER_BOUND = 2;

    private final int searchDepth;

    private final Map<String, TTEntry> transpositionTable =
            new HashMap<>();

    private Set<String> previousPositionKeys =
            new HashSet<>();

    public Minimax(int searchDepth) {

        if (searchDepth < 1) {
            throw new IllegalArgumentException(
                    "Search depth must be at least 1");
        }

        this.searchDepth = searchDepth;
    }

    // Best move with iterative deepening
    public Move findBestMove(
            Board board,
            Color aiColor,
            List<String> previousPositions) {

        if (board == null || aiColor == null
                || previousPositions == null) {
            throw new IllegalArgumentException(
                    "Arguments cannot be null");
        }

        List<Move> legalMoves =
                MoveValidator.getAllLegalMoves(board, aiColor);

        if (legalMoves.isEmpty()) {
            return null;
        }

        previousPositionKeys =
                new HashSet<>(previousPositions);

        transpositionTable.clear();

        Move bestMove = legalMoves.get(0);

        // Iterative Deepening: depth 1, 2, 3...
        for (int depth = 1; depth <= searchDepth; depth++) {

            Move currentBest = null;
            int bestScore = -INF;

            List<Move> orderedMoves =
                    orderMoves(board, legalMoves, bestMove);

            int alpha = -INF;
            int beta = INF;

            for (Move move : orderedMoves) {

                Board newBoard = applyMove(board, move);

                int score = search(
                        newBoard,
                        depth - 1,
                        aiColor.opposite(),
                        aiColor,
                        alpha,
                        beta,
                        0);

                String position =
                        PositionKey.of(newBoard, aiColor.opposite());

                // Repetition penalty
                if (previousPositionKeys.contains(position)) {
                    score -= 500;
                }

                // Avoid immediately reversing the previous move
                Move lastMove = board.getLastMove();

                if (lastMove != null
                        && move.getFromRow() == lastMove.getToRow()
                        && move.getFromCol() == lastMove.getToCol()
                        && move.getToRow() == lastMove.getFromRow()
                        && move.getToCol() == lastMove.getFromCol()) {

                    score -= 80;
                }

                if (score > bestScore) {
                    bestScore = score;
                    currentBest = move;
                }

                alpha = Math.max(alpha, bestScore);
            }

            if (currentBest != null) {
                bestMove = currentBest;
            }
        }

        return bestMove;
    }

    // Alpha-Beta Minimax Search
    private int search(
            Board board,
            int depth,
            Color currentColor,
            Color aiColor,
            int alpha,
            int beta,
            int ply) {

        List<Move> moves =
                MoveValidator.getAllLegalMoves(board, currentColor);

        if (moves.isEmpty()) {

            if (MoveValidator.isKingInCheck(board, currentColor)) {
                return currentColor == aiColor
                        ? -MATE_SCORE + ply
                        : MATE_SCORE - ply;
            }

            return 0;
        }

        if (depth <= 0) {
            return quiescence(
                    board, alpha, beta, currentColor,
                    aiColor, QUIESCENCE_DEPTH, ply);
        }

        String key = createSearchKey(board, currentColor);

        int originalAlpha = alpha;
        int originalBeta = beta;

        TTEntry cached = transpositionTable.get(key);

        if (cached != null && cached.depth >= depth) {

            if (cached.flag == EXACT) {
                return cached.score;
            }

            if (cached.flag == LOWER_BOUND) {
                alpha = Math.max(alpha, cached.score);
            }

            if (cached.flag == UPPER_BOUND) {
                beta = Math.min(beta, cached.score);
            }

            if (alpha >= beta) {
                return cached.score;
            }
        }

        Move preferredMove =
                cached == null ? null : cached.bestMove;

        moves = orderMoves(board, moves, preferredMove);

        int bestScore;
        Move bestMove = null;

        if (currentColor == aiColor) {

            bestScore = -INF;

            for (Move move : moves) {

                Board newBoard = applyMove(board, move);

                int score = search(
                        newBoard,
                        depth - 1,
                        currentColor.opposite(),
                        aiColor,
                        alpha,
                        beta,
                        ply + 1);

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = move;
                }

                alpha = Math.max(alpha, bestScore);

                if (alpha >= beta) {
                    break;
                }
            }

        } else {

            bestScore = INF;

            for (Move move : moves) {

                Board newBoard = applyMove(board, move);

                int score = search(
                        newBoard,
                        depth - 1,
                        currentColor.opposite(),
                        aiColor,
                        alpha,
                        beta,
                        ply + 1);

                if (score < bestScore) {
                    bestScore = score;
                    bestMove = move;
                }

                beta = Math.min(beta, bestScore);

                if (alpha >= beta) {
                    break;
                }
            }
        }

        int flag = EXACT;

        if (bestScore <= originalAlpha) {
            flag = UPPER_BOUND;
        } else if (bestScore >= originalBeta) {
            flag = LOWER_BOUND;
        }

        transpositionTable.put(
                key,
                new TTEntry(depth, bestScore, flag, bestMove));

        return bestScore;
    }

    // Quiescence Search: captures ko further examine karta hai
    private int quiescence(
            Board board,
            int alpha,
            int beta,
            Color currentColor,
            Color aiColor,
            int depth,
            int ply) {

        boolean inCheck =
                MoveValidator.isKingInCheck(board, currentColor);

        int standPat = evaluateBoard(board, aiColor);

        if (depth <= 0) {
            return standPat;
        }

        if (!inCheck) {

            if (currentColor == aiColor) {

                if (standPat >= beta) {
                    return beta;
                }

                alpha = Math.max(alpha, standPat);

            } else {

                if (standPat <= alpha) {
                    return alpha;
                }

                beta = Math.min(beta, standPat);
            }
        }

        List<Move> moves =
                MoveValidator.getAllLegalMoves(board, currentColor);

        if (moves.isEmpty()) {
            if (inCheck) {
                return currentColor == aiColor
                        ? -MATE_SCORE + ply
                        : MATE_SCORE - ply;
            }

            return standPat;
        }

        List<Move> tacticalMoves = new ArrayList<>();

        for (Move move : moves) {

            if (inCheck || isTacticalMove(board, move)) {
                tacticalMoves.add(move);
            }
        }

        tacticalMoves = orderMoves(board, tacticalMoves, null);

        int bestScore = inCheck
                ? (currentColor == aiColor ? -INF : INF)
                : standPat;

        for (Move move : tacticalMoves) {

            Board newBoard = applyMove(board, move);

            int score = quiescence(
                    newBoard,
                    alpha,
                    beta,
                    currentColor.opposite(),
                    aiColor,
                    depth - 1,
                    ply + 1);

            if (currentColor == aiColor) {

                bestScore = Math.max(bestScore, score);
                alpha = Math.max(alpha, bestScore);

            } else {

                bestScore = Math.min(bestScore, score);
                beta = Math.min(beta, bestScore);
            }

            if (alpha >= beta) {
                break;
            }
        }

        return bestScore;
    }

    // Board par move apply karta hai
    private Board applyMove(Board board, Move move) {

        Board copy = board.copy();

        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        Piece piece = copy.getPiece(fromRow, fromCol);

        if (piece == null) {
            return copy;
        }

        Piece target = copy.getPiece(toRow, toCol);

        // En Passant
        if (piece.getType() == PieceType.PAWN
                && fromCol != toCol
                && target == null) {

            copy.setPiece(fromRow, toCol, null);
        }

        // Castling
        if (piece.getType() == PieceType.KING
                && Math.abs(toCol - fromCol) == 2) {

            int rookCol = toCol > fromCol ? 7 : 0;

            int newRookCol = toCol > fromCol
                    ? fromCol + 1 : fromCol - 1;

            Piece rook = copy.getPiece(fromRow, rookCol);

            if (rook != null) {
                rook.setMoved(true);
                copy.setPiece(fromRow, newRookCol, rook);
                copy.setPiece(fromRow, rookCol, null);
            }
        }

        piece.setMoved(true);

        copy.setPiece(toRow, toCol, piece);
        copy.setPiece(fromRow, fromCol, null);

        // Pawn Promotion
        if (piece.getType() == PieceType.PAWN
                && (toRow == 0 || toRow == 7)) {

            Piece promoted = createPromotedPiece(
                    move.getPromotionType(), piece.getColor());

            promoted.setMoved(true);
            copy.setPiece(toRow, toCol, promoted);
        }

        copy.setLastMove(move);

        return copy;
    }

    private Piece createPromotedPiece(
            PieceType type, Color color) {

        switch (type) {

            case ROOK:
                return new model.Rook(color);

            case BISHOP:
                return new model.Bishop(color);

            case KNIGHT:
                return new model.Knight(color);

            default:
                return new model.Queen(color);
        }
    }

    // Improved board evaluation
    private int evaluateBoard(Board board, Color aiColor) {

        int score = 0;

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece = board.getPiece(row, col);

                if (piece == null) {
                    continue;
                }

                boolean ownPiece = piece.getColor() == aiColor;

                int sign = ownPiece ? 1 : -1;

                int value = getPieceValue(piece.getType());

                int positionalBonus =
                        getPositionBonus(piece, row, col);

                score += sign * (value + positionalBonus);
            }
        }

        // King safety
        if (MoveValidator.isKingInCheck(board, aiColor)) {
            score -= 100;
        }

        if (MoveValidator.isKingInCheck(
                board, aiColor.opposite())) {
            score += 100;
        }

        return score;
    }

    // Piece positioning and development
    private int getPositionBonus(
            Piece piece, int row, int col) {

        int bonus = 0;

        int centerDistance =
                Math.abs(3 - row) + Math.abs(3 - col);

        int centerBonus = (6 - centerDistance) * 5;

        switch (piece.getType()) {

            case PAWN:

                int progress = piece.getColor() == Color.WHITE
                        ? 6 - row : row - 1;

                bonus += progress * 8;
                bonus += centerBonus;
                break;

            case KNIGHT:

                bonus += centerBonus * 3;
                break;

            case BISHOP:

                bonus += centerBonus * 2;
                break;

            case QUEEN:

                bonus += centerBonus;
                break;

            case ROOK:

                if ((piece.getColor() == Color.WHITE && row == 1)
                        || (piece.getColor() == Color.BLACK
                        && row == 6)) {
                    bonus += 15;
                }
                break;

            case KING:

                // King ko early game mein safer side par rakhna
                if (!piece.hasMoved()) {
                    bonus += 10;
                }
                break;

            default:
                break;
        }

        return bonus;
    }

    private int getPieceValue(PieceType type) {

        switch (type) {

            case PAWN:
                return 100;

            case KNIGHT:
                return 320;

            case BISHOP:
                return 330;

            case ROOK:
                return 500;

            case QUEEN:
                return 900;

            case KING:
                return 20000;

            default:
                return 0;
        }
    }

    // Move ordering
    private List<Move> orderMoves(
            Board board,
            List<Move> moves,
            Move preferredMove) {

        List<Move> ordered = new ArrayList<>(moves);

        Collections.sort(ordered, (first, second) -> {

            int firstScore =
                    getMoveOrderingScore(board, first);

            int secondScore =
                    getMoveOrderingScore(board, second);

            if (preferredMove != null) {

                if (first.equals(preferredMove)) {
                    firstScore += 100000;
                }

                if (second.equals(preferredMove)) {
                    secondScore += 100000;
                }
            }

            return Integer.compare(secondScore, firstScore);
        });

        return ordered;
    }

    private int getMoveOrderingScore(
            Board board, Move move) {

        Piece movingPiece = board.getPiece(
                move.getFromRow(), move.getFromCol());

        if (movingPiece == null) {
            return 0;
        }

        Piece targetPiece = board.getPiece(
                move.getToRow(), move.getToCol());

        int score = 0;

        if (targetPiece != null
                && targetPiece.getColor() != movingPiece.getColor()) {

            score += 10 * getPieceValue(targetPiece.getType())
                    - getPieceValue(movingPiece.getType());
        }

        // En Passant
        else if (isEnPassant(board, move, movingPiece)) {
            score += 900;
        }

        // Promotion
        if (movingPiece.getType() == PieceType.PAWN
                && (move.getToRow() == 0
                || move.getToRow() == 7)) {

            score += getPieceValue(
                    move.getPromotionType()) - 100;
        }

        return score;
    }

    private boolean isTacticalMove(Board board, Move move) {

        Piece piece = board.getPiece(
                move.getFromRow(), move.getFromCol());

        if (piece == null) {
            return false;
        }

        Piece target = board.getPiece(
                move.getToRow(), move.getToCol());

        return target != null
                || isEnPassant(board, move, piece)
                || (piece.getType() == PieceType.PAWN
                && (move.getToRow() == 0
                || move.getToRow() == 7));
    }

    private boolean isEnPassant(
            Board board, Move move, Piece piece) {

        return piece.getType() == PieceType.PAWN
                && move.getFromCol() != move.getToCol()
                && board.getPiece(
                        move.getToRow(), move.getToCol()) == null;
    }

    // Search key includes moved status and last move
    private String createSearchKey(
            Board board, Color currentTurn) {

        StringBuilder key = new StringBuilder();

        key.append(PositionKey.of(board, currentTurn));
        key.append("#");

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece = board.getPiece(row, col);

                if (piece == null) {
                    key.append("-");
                } else {
                    key.append(piece.hasMoved() ? "1" : "0");
                }
            }
        }

        Move lastMove = board.getLastMove();

        if (lastMove != null) {
            key.append("#")
               .append(lastMove.getFromRow())
               .append(lastMove.getFromCol())
               .append(lastMove.getToRow())
               .append(lastMove.getToCol());
        }

        return key.toString();
    }

    // Transposition Table entry
    private static class TTEntry {

        final int depth;
        final int score;
        final int flag;
        final Move bestMove;

        TTEntry(
                int depth,
                int score,
                int flag,
                Move bestMove) {

            this.depth = depth;
            this.score = score;
            this.flag = flag;
            this.bestMove = bestMove;
        }
    }
}
