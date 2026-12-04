
package ai;

import java.util.List;
import java.util.ArrayList;

import engine.MoveValidator;
import model.Board;
import model.Color;
import model.Move;

public class AIPlayer {

    private final int searchDepth;

    public AIPlayer() {
        this(3);
    }

    public AIPlayer(int searchDepth) {
        if (searchDepth < 1) {
            throw new IllegalArgumentException(
                "Search depth must be at least 1"
            );
        }

        this.searchDepth = searchDepth;
    }

    public Move chooseMove(Board board, Color aiColor) {
        return chooseMove(board, aiColor, new ArrayList<>());
    }

    public Move chooseMove(
            Board board,
            Color aiColor,
            List<String> previousPositions) {

        if (board == null || aiColor == null
                || previousPositions == null) {
            throw new IllegalArgumentException(
                "Arguments cannot be null"
            );
        }

        List<Move> legalMoves =
                MoveValidator.getAllLegalMoves(board, aiColor);

        if (legalMoves.isEmpty()) {
            return null;
        }

        Minimax minimax = new Minimax(searchDepth);

        return minimax.findBestMove(
                board, aiColor, previousPositions);
    }
}
