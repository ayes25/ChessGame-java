package model;

public class Queen extends Piece {

    public Queen(Color color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    protected String getBaseSymbol() {
        return "Q";
    }

    @Override
    public Piece copy() {
        Queen copy = new Queen(getColor());
        copy.setMoved(this.hasMoved());
        return copy;
    }

    @Override
    public boolean canMove(Board board, Move move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);

        boolean isStraight = (fromRow == toRow) || (fromCol == toCol);
        boolean isDiagonal = (rowDiff == colDiff);

        if (!isStraight && !isDiagonal) {
            return false;
        }

        return board.isPathClear(fromRow, fromCol, toRow, toCol);
    }
}