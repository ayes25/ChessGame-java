
package test;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import ai.AIPlayer;
import engine.GameEngine;
import model.Color;
import model.Move;

public class AIIntegrationTest {

    public static void main(String[] args) {

        GameEngine game = new GameEngine();

        AIPlayer whiteAI = new AIPlayer(2);
        AIPlayer blackAI = new AIPlayer(2);

        int moveCount = 0;
        int maxMoves = 100;

        Map<String, Integer> positionCounts = new HashMap<>();

        List<String> previousPositions = new ArrayList<>();
String initialPosition = ai.PositionKey.of(
        game.getBoard(), game.getCurrentTurn());
        positionCounts.put(initialPosition, 1);
        previousPositions.add(initialPosition);

        boolean repetitionDetected = false;

        System.out.println("=== COMPLETE AI VS AI GAME ===");

        while (!game.isGameOver() && moveCount < maxMoves) {

            Color currentTurn = game.getCurrentTurn();

            AIPlayer currentAI;

            if (currentTurn == Color.WHITE) {
                currentAI = whiteAI;
            } else {
                currentAI = blackAI;
            }

            Move move = currentAI.chooseMove(
                    game.getBoard(),
                    currentTurn,
                    previousPositions
            );

            if (move == null) {
                System.out.println("No legal move available.");
                break;
            }

            boolean success = game.makeMove(move);

            if (success) {

                moveCount++;

                System.out.println(
                        currentTurn + ": " + move);
String position = ai.PositionKey.of(
        game.getBoard(), game.getCurrentTurn());

                previousPositions.add(position);

                int count = positionCounts.getOrDefault(
                        position, 0) + 1;

                positionCounts.put(position, count);

                if (count >= 3) {

                    System.out.println(
                            "REPEATED POSITION DETECTED!");

                    repetitionDetected = true;
                    break;
                }

            } else {

                System.out.println("Invalid AI move: " + move);
                break;
            }
        }

        System.out.println("\n=== GAME RESULT ===");

        System.out.println("Total Moves: " + moveCount);
        System.out.println("Game Status: " + game.getStatus());
        System.out.println("Winner: " + game.getWinner());

        System.out.println(
                "Repetition Detected: " + repetitionDetected);

        game.getBoard().print();
    }

   
}
