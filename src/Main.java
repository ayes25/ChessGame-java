import engine.GameEngine;
import model.Color;
import model.Move;

public class Main {
    public static void main(String[] args) {
        GameEngine game = new GameEngine();

        System.out.println("=== 1. Scholar's Mate (Checkmate & Scoring Test) ===");
        play(game, new Move(6, 4, 4, 4)); // White: e2 -> e4
        play(game, new Move(1, 4, 3, 4)); // Black: e7 -> e5
        play(game, new Move(7, 5, 4, 2)); // White: f1 -> c4 (Bishop)
        play(game, new Move(0, 1, 2, 2)); // Black: b8 -> c6 (Knight)
        play(game, new Move(7, 3, 3, 7)); // White: d1 -> h5 (Queen)
        play(game, new Move(0, 6, 2, 5)); // Black: g8 -> f6 (Knight)
        play(game, new Move(3, 7, 1, 5)); // White: h5 -> f7 (Checkmate!)

        game.getBoard().print();
        System.out.println("Game Status : " + game.getStatus());
        System.out.println("Winner      : " + game.getWinner());
        System.out.println("White Points: " + game.getScore(Color.WHITE)); // 3
        System.out.println("Black Points: " + game.getScore(Color.BLACK)); // 0

        System.out.println("\n=== 2. En Passant & Castling Test ===");
        game.resetGame();
        play(game, new Move(6, 4, 4, 4)); // e2 -> e4
        play(game, new Move(1, 0, 2, 0)); // a7 -> a6
        play(game, new Move(4, 4, 3, 4)); // e4 -> e5
        play(game, new Move(1, 3, 3, 3)); // d7 -> d5
        play(game, new Move(3, 4, 2, 3)); // e5 -> d6 (En Passant!)
        play(game, new Move(2, 0, 3, 0)); // a6 -> a5
        play(game, new Move(7, 6, 5, 5)); // g1 -> f3
        play(game, new Move(3, 0, 4, 0)); // a5 -> a4
        play(game, new Move(7, 5, 4, 2)); // f1 -> c4
        play(game, new Move(4, 0, 5, 0)); // a4 -> a3
        play(game, new Move(7, 4, 7, 6)); // e1 -> g1 (Castling!)

        game.getBoard().print();
        System.out.println("Captured Black Pieces: " + game.getCapturedBlack().size());
    }

    private static void play(GameEngine game, Move move) {
        boolean success = game.makeMove(move);
        System.out.println(move + " -> " + (success ? "OK (" + game.getStatus() + ")" : "INVALID"));
    }
}