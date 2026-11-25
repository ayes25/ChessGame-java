package model;

import java.util.Objects;

public class Move {
    private final int fromRow;
    private final int fromCol;
    private final int toRow;
    private final int toCol;
    private final PieceType promotionType;

    // Normal move constructor (agar pawn aakhri line par jaye toh default QUEEN banega)
    public Move(int fromRow, int fromCol, int toRow, int toCol) {
        this(fromRow, fromCol, toRow, toCol, PieceType.QUEEN);
    }

    // Promotion choice ke saath constructor (QUEEN, ROOK, BISHOP, KNIGHT)
    public Move(int fromRow, int fromCol, int toRow, int toCol, PieceType promotionType) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;

        if (promotionType == null || promotionType == PieceType.PAWN || promotionType == PieceType.KING) {
            this.promotionType = PieceType.QUEEN;
        } else {
            this.promotionType = promotionType;
        }
    }

    public int getFromRow()             { return fromRow; }
    public int getFromCol()             { return fromCol; }
    public int getToRow()               { return toRow; }
    public int getToCol()               { return toCol; }
    public PieceType getPromotionType() { return promotionType; }

    @Override
    public String toString() {
        return toChessSquare(fromRow, fromCol) + " -> " + toChessSquare(toRow, toCol);
    }

    private String toChessSquare(int row, int col) {
        char file = (char) ('a' + col);
        int rank = 8 - row;
        return "" + file + rank;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Move)) return false;
        Move move = (Move) o;
        return fromRow == move.fromRow && fromCol == move.fromCol
                && toRow == move.toRow && toCol == move.toCol
                && promotionType == move.promotionType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fromRow, fromCol, toRow, toCol, promotionType);
    }
}