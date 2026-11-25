package model;

public class King extends Piece {

    public King(Color color) {
        super(color, PieceType.KING);
    }

    @Override
    protected String getBaseSymbol() {
        return "K";
    }

    @Override
    public Piece copy() {
        King copy = new King(getColor());
        copy.setMoved(this.hasMoved());
        return copy;
    }

    @Override
    public boolean canMove(Board board, Move move) {
        int rowDiff = Math.abs(move.getToRow() - move.getFromRow());
        int colDiff = Math.abs(move.getToCol() - move.getFromCol());

        // King har direction mein sirf 1 kadam chal sakta hai
        return rowDiff <= 1 && colDiff <= 1;
    }
}