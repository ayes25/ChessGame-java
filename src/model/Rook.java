package model;

public class Rook extends Piece {

    public Rook(Color color) {
        super(color, PieceType.ROOK);
    }

    @Override
    protected String getBaseSymbol() {
        return "R";
    }

    @Override
    public Piece copy() {
        Rook copy = new Rook(getColor());
        copy.setMoved(this.hasMoved());
        return copy;
    }

    @Override
    public boolean canMove(Board board, Move move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        // Rook sirf seedhi line (same row ya same column) mein chalta hai
        boolean isStraight = (fromRow == toRow) || (fromCol == toCol);
        if (!isStraight) {
            return false;
        }

        // Beech mein koi mohra nahi hona chahiye
        return board.isPathClear(fromRow, fromCol, toRow, toCol);
    }
}