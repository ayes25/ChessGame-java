package model;

public class Bishop extends Piece {

    public Bishop(Color color) {
        super(color, PieceType.BISHOP);
    }

    @Override
    protected String getBaseSymbol() {
        return "B";
    }

    @Override
    public Piece copy() {
        Bishop copy = new Bishop(getColor());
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

        // Diagonal move mein row aur column ka fasla barabar hota hai
        if (rowDiff != colDiff) {
            return false;
        }

        return board.isPathClear(fromRow, fromCol, toRow, toCol);
    }
}