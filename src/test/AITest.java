
package test;

import ai.AIPlayer;
import engine.MoveValidator;
import model.Board;
import model.Color;
import model.Move;

public class AITest {

    public static void main(String[] args) {

        AIPlayer ai = new AIPlayer(2);

        // Test 1: AI as White
        Board whiteBoard = new Board();

        Move whiteMove = ai.chooseMove(
                whiteBoard, Color.WHITE);

        System.out.println("WHITE AI TEST");

        if (whiteMove != null &&
                MoveValidator.isValidMove(whiteBoard, whiteMove)) {

            System.out.println("PASS: White AI selected a legal move.");
            System.out.println("Move: " + whiteMove);

        } else {
            System.out.println("FAIL: White AI did not select a legal move.");
        }

        // Test 2: AI as Black
        Board blackBoard = new Board();

        Move blackMove = ai.chooseMove(
                blackBoard, Color.BLACK);

        System.out.println("\nBLACK AI TEST");

        if (blackMove != null &&
                MoveValidator.isValidMove(blackBoard, blackMove)) {

            System.out.println("PASS: Black AI selected a legal move.");
            System.out.println("Move: " + blackMove);

        } else {
            System.out.println("FAIL: Black AI did not select a legal move.");
        }

        // Test 3: Original board should remain unchanged
        Board originalBoard = new Board();

        ai.chooseMove(originalBoard, Color.WHITE);

        boolean boardUnchanged =
                originalBoard.getPiece(6, 0) != null &&
                originalBoard.getPiece(7, 4) != null;

        System.out.println("\nBOARD COPY TEST");
        
        // Test 4: AI should capture opponent's piece

        Board captureBoard = new Board();

        // Board clear karo
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                captureBoard.setPiece(r, c, null);
            }
        }

        // Required pieces place karo
        captureBoard.setPiece(7, 4, new model.King(Color.WHITE));
        captureBoard.setPiece(0, 4, new model.King(Color.BLACK));

        captureBoard.setPiece(4, 3, new model.Queen(Color.WHITE));
        captureBoard.setPiece(3, 3, new model.Rook(Color.BLACK));

        AIPlayer captureAI = new AIPlayer(2);

        Move captureMove =
                captureAI.chooseMove(captureBoard, Color.WHITE);

        System.out.println("\nCAPTURE TEST");

        if (captureMove != null
                && captureMove.getFromRow() == 4
                && captureMove.getFromCol() == 3
                && captureMove.getToRow() == 3
                && captureMove.getToCol() == 3) {

            System.out.println("PASS: AI selected the capture move.");
            System.out.println("Move: " + captureMove);

        } else {
            System.out.println("FAIL: AI did not select the expected capture.");
            System.out.println("Selected move: " + captureMove);
        }


        // Test 5: AI should find checkmate

        Board mateBoard = new Board();

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                mateBoard.setPiece(r, c, null);
            }
        }

        mateBoard.setPiece(0, 0, new model.King(Color.BLACK));
        mateBoard.setPiece(2, 2, new model.King(Color.WHITE));
        mateBoard.setPiece(2, 1, new model.Queen(Color.WHITE));

        AIPlayer mateAI = new AIPlayer(2);

        Move mateMove = mateAI.chooseMove(
                mateBoard, Color.WHITE);

        System.out.println("\nCHECKMATE TEST");

        if (mateMove != null) {
            Board resultBoard = mateBoard.copy();

            // Test position par move apply karo
            int fr = mateMove.getFromRow();
            int fc = mateMove.getFromCol();
            int tr = mateMove.getToRow();
            int tc = mateMove.getToCol();

            model.Piece movingPiece = resultBoard.getPiece(fr, fc);

            resultBoard.setPiece(tr, tc, movingPiece);
            resultBoard.setPiece(fr, fc, null);

            if (engine.MoveValidator.isCheckmate(
                    resultBoard, Color.BLACK)) {

                System.out.println("PASS: AI found a checkmate move.");
                System.out.println("Move: " + mateMove);

            } else {
                System.out.println("FAIL: AI did not find checkmate.");
                System.out.println("Selected move: " + mateMove);
            }
        } else {
            System.out.println("FAIL: AI returned no move.");
        }
// Test 6: Stalemate Test

Board stalemateBoard = new Board();

for (int r = 0; r < 8; r++) {
    for (int c = 0; c < 8; c++) {
        stalemateBoard.setPiece(r, c, null);
    }
}

stalemateBoard.setPiece(0, 0, new model.King(Color.BLACK));
stalemateBoard.setPiece(2, 2, new model.King(Color.WHITE));
stalemateBoard.setPiece(1, 2, new model.Queen(Color.WHITE));

System.out.println("\nSTALEMATE TEST");

boolean stalemate = MoveValidator.isStalemate(
        stalemateBoard, Color.BLACK);

if (stalemate) {
    System.out.println("PASS: Stalemate position detected.");
} else {
    System.out.println("FAIL: Stalemate not detected.");
}
// Test 7: King Safety Test

Board safetyBoard = new Board();

for (int r = 0; r < 8; r++) {
    for (int c = 0; c < 8; c++) {
        safetyBoard.setPiece(r, c, null);
    }
}

// White King
safetyBoard.setPiece(7, 4, new model.King(Color.WHITE));

// Black King
safetyBoard.setPiece(0, 0, new model.King(Color.BLACK));

// Black Rook
safetyBoard.setPiece(0, 4, new model.Rook(Color.BLACK));

// White Rook
safetyBoard.setPiece(6, 4, new model.Rook(Color.WHITE));

Move unsafeMove = new Move(6, 4, 6, 5);

System.out.println("\nKING SAFETY TEST");

if (!MoveValidator.isValidMove(safetyBoard, unsafeMove)) {
    System.out.println("PASS: AI cannot make a move that exposes its King.");
} else {
    System.out.println("FAIL: Unsafe move was accepted.");
}
        if (boardUnchanged) {
            System.out.println("PASS: Original board remains unchanged.");
        } else {
            System.out.println("FAIL: Original board was changed.");
        }
    }
    
}
