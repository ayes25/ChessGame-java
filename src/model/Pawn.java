package model;

public class Pawn extends Piece {

    public Pawn(Color color) {
        super(color, PieceType.PAWN);
    }

    @Override
    protected String getBaseSymbol() {
        return "P";
    }

    @Override
    public Piece copy() {
        Pawn copy = new Pawn(getColor());
        copy.setMoved(this.hasMoved());
        return copy;
    }

    @Override
    public boolean canMove(Board board, Move move) {
        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        int rowDiff = toRow - fromRow;
        int colDiff = toCol - fromCol;

        // White upar jata hai (-1), Black neeche aata hai (+1)
        int direction = (getColor() == Color.WHITE) ? -1 : 1;
        int startRow = (getColor() == Color.WHITE) ? 6 : 1;

        Piece target = board.getPiece(toRow, toCol);

        // 1. Seedha 1 kadam aage (khana khali hona chahiye)
        if (colDiff == 0 && rowDiff == direction && target == null) {
            return true;
        }

        // 2. Starting line se 2 kadam aage (dono khane khali hone chahiye)
        if (colDiff == 0 && rowDiff == 2 * direction && fromRow == startRow) {
            Piece middleSquare = board.getPiece(fromRow + direction, fromCol);
            if (middleSquare == null && target == null) {
                return true;
            }
        }

        // 3. Tircha (diagonal) capture jab dushman ka mohra samne ho
        if (Math.abs(colDiff) == 1 && rowDiff == direction && target != null) {
            if (target.getColor() != getColor()) {
                return true;
            }
        }

        // 4. En Passant special capture
        if (Math.abs(colDiff) == 1 && rowDiff == direction && target == null) {
            Move lastMove = board.getLastMove();
            if (lastMove != null) {
                Piece lastPiece = board.getPiece(lastMove.getToRow(), lastMove.getToCol());
                boolean isEnemyPawn = (lastPiece != null)
                        && (lastPiece.getType() == PieceType.PAWN)
                        && (lastPiece.getColor() != getColor());
                boolean movedTwoSquares = Math.abs(lastMove.getToRow() - lastMove.getFromRow()) == 2;
                boolean landedBesideUs = (lastMove.getToRow() == fromRow) && (lastMove.getToCol() == toCol);

                if (isEnemyPawn && movedTwoSquares && landedBesideUs) {
                    return true;
                }
            }
        }

        return false;
    }
}