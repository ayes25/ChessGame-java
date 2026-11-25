package model;

public class Knight extends Piece {

    public Knight(Color color) {
        super(color, PieceType.KNIGHT);
    }

    @Override
    protected String getBaseSymbol() {
        return "N";
    }

    @Override
    public Piece copy() {
        Knight copy = new Knight(getColor());
        copy.setMoved(this.hasMoved());
        return copy;
    }

    @Override
    public boolean canMove(Board board, Move move) {
        int rowDiff = Math.abs(move.getToRow() - move.getFromRow());
        int colDiff = Math.abs(move.getToCol() - move.getFromCol());

        // "L" shape: 2 kadam aik taraf, 1 kadam doosri taraf (jump allowed hai)
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }
}