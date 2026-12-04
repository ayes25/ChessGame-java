
package ai;

import model.Board;
import model.Color;
import model.Piece;

public class PositionKey {

    public static String of(Board board, Color turn) {

        StringBuilder key = new StringBuilder();

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece = board.getPiece(row, col);

                if (piece == null) {
                    key.append(".");
                } else {
                    key.append(piece.getColor())
                       .append(":")
                       .append(piece.getType());
                }

                key.append("|");
            }
        }

        key.append(turn);

        return key.toString();
    }
}
