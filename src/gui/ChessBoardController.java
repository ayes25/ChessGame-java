
package gui;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import ai.AIPlayer;
import engine.GameEngine;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Board;
import model.GameStatus;
import model.Move;
import model.Piece;
import model.PieceType;

public class ChessBoardController {

    private static final int SIZE = 8;

    private static final String LIGHT_COLOR = "#ebecd0";
    private static final String GREEN_COLOR = "#739552";
    private static final String SELECTED_COLOR = "#f5f682";

    @FXML private GridPane chessGrid;
    @FXML private Label modeBadgeLabel;
    @FXML private Label whitePlayerLabel;
    @FXML private Label blackPlayerLabel;
    @FXML private Label whiteStatusLabel;
    @FXML private Label blackStatusLabel;
    @FXML private Label feedbackLabel;
    @FXML private VBox resultOverlay;
    @FXML private Label resultTitleLabel;
    @FXML private Label resultDetailLabel;

    private GameEngine engine;
    private final AIPlayer aiPlayer = new AIPlayer(3);

    private model.Color humanColor = model.Color.WHITE;
    private model.Color aiColor = model.Color.BLACK;

    private int selectedRow = -1;
    private int selectedCol = -1;

    private boolean gameEnded = false;
    private boolean aiThinking = false;

    private final List<String> moveLog = new ArrayList<>();

    private boolean isComputerMode() {
        return "Human vs Computer".equals(GameSession.gameMode);
    }

    @FXML
    public void initialize() {
        try {
            String player = (GameSession.playerName == null ||
                    GameSession.playerName.isBlank())
                    ? "Player" : GameSession.playerName;
if (isComputerMode()) {
    if (!choosePlayerColor()) {
        javafx.application.Platform.runLater(() -> {
            try {
                ChessBoardApp.setRoot("main_menu");
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        return;
    }
}
updatePlayerLabels(player);
            if (modeBadgeLabel != null) {
                modeBadgeLabel.setText("Mode: " + GameSession.gameMode);
            }

            resetGame();

        } catch (Exception ex) {
            showWarning("Board initialization error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

   private boolean choosePlayerColor() {

    List<String> choices = List.of("White", "Black");

    ChoiceDialog<String> dialog =
            new ChoiceDialog<>("White", choices);

    dialog.setTitle("Choose Your Color");
    dialog.setHeaderText("Select your chess color");
    dialog.setContentText("Which color do you want to play?");

    java.util.Optional<String> result = dialog.showAndWait();

    if (result.isEmpty()) {
        return false;
    }

    String choice = result.get();

    if ("Black".equals(choice)) {
        humanColor = model.Color.BLACK;
        aiColor = model.Color.WHITE;
    } else {
        humanColor = model.Color.WHITE;
        aiColor = model.Color.BLACK;
    }

    return true;
}

    private void updatePlayerLabels(String player) {

        if (isComputerMode()) {

            if (whitePlayerLabel != null) {
                whitePlayerLabel.setText(
                    aiColor == model.Color.WHITE
                    ? "Computer — Minimax (White)"
                    : player + " (White)"
                );
            }

            if (blackPlayerLabel != null) {
                blackPlayerLabel.setText(
                    aiColor == model.Color.BLACK
                    ? "Computer — Minimax (Black)"
                    : player + " (Black)"
                );
            }

        } else {

            if (whitePlayerLabel != null) {
                whitePlayerLabel.setText(player + " (White)");
            }

            if (blackPlayerLabel != null) {
                blackPlayerLabel.setText("Player 2 (Black)");
            }
        }
    }

    private void resetGame() {

        engine = new GameEngine();

        selectedRow = -1;
        selectedCol = -1;

        gameEnded = false;
        aiThinking = false;

        moveLog.clear();

        if (resultOverlay != null) {
            resultOverlay.setVisible(false);
            resultOverlay.setManaged(false);
        }

        updateTurnText();
        drawBoard();

        showInfo("White to move.");

        if (isComputerMode() && engine.getCurrentTurn() == aiColor) {
            makeAIMove();
        }
    }

    private void drawBoard() {

        if (chessGrid == null || engine == null) {
            return;
        }

        chessGrid.getChildren().clear();

        for (int row = 0; row < SIZE; row++) {

            for (int col = 0; col < SIZE; col++) {

                StackPane square = new StackPane();

                square.setPrefSize(54, 54);
                square.setMinSize(54, 54);
                square.setMaxSize(54, 54);
                square.setAlignment(Pos.CENTER);

                String squareColor =
                        ((row + col) % 2 == 0)
                        ? LIGHT_COLOR : GREEN_COLOR;

                if (row == selectedRow && col == selectedCol) {
                    squareColor = SELECTED_COLOR;
                }

                square.setStyle(
                    "-fx-background-color: " + squareColor +
                    "; -fx-cursor: hand;"
                );

                Piece piece = engine.getBoard().getPiece(row, col);

                if (piece != null) {

                    Label pieceLabel = new Label(
                        getUnicodePiece(piece)
                    );

                    DropShadow outline = new DropShadow();
                    outline.setRadius(2.5);
                    outline.setSpread(0.75);

                    if (piece.getColor() == model.Color.WHITE) {

                        outline.setColor(
                            javafx.scene.paint.Color.web("#141414")
                        );

                        pieceLabel.setStyle(
                            "-fx-font-size: 34px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: #ffffff;"
                        );

                    } else {

                        outline.setColor(
                            javafx.scene.paint.Color.web("#ebecd0", 0.35)
                        );

                        pieceLabel.setStyle(
                            "-fx-font-size: 34px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: #111111;"
                        );
                    }

                    pieceLabel.setEffect(outline);
                    square.getChildren().add(pieceLabel);
                }

                final int r = row;
                final int c = col;

                square.setOnMouseClicked(
                    e -> handleSquareClick(r, c)
                );

                chessGrid.add(square, col, row);
            }
        }
    }

    private String getUnicodePiece(Piece piece) {

        boolean white = piece.getColor() == model.Color.WHITE;

        switch (piece.getType()) {

            case KING:
                return white ? "♔" : "♚";

            case QUEEN:
                return white ? "♕" : "♛";

            case ROOK:
                return white ? "♖" : "♜";

            case BISHOP:
                return white ? "♗" : "♝";

            case KNIGHT:
                return white ? "♘" : "♞";

            case PAWN:
                return white ? "♙" : "♟";

            default:
                return "";
        }
    }

    private void handleSquareClick(int row, int col) {

        if (gameEnded || aiThinking) {
            return;
        }

        if (isComputerMode() &&
                engine.getCurrentTurn() != humanColor) {
            return;
        }

        Piece clickedPiece =
                engine.getBoard().getPiece(row, col);

        if (selectedRow == -1) {

            if (clickedPiece == null) {
                return;
            }

            if (clickedPiece.getColor() != engine.getCurrentTurn()) {
                showWarning("Ye aapki turn nahi hai!");
                return;
            }

            selectedRow = row;
            selectedCol = col;

            showInfo("Piece selected. Choose destination.");
            drawBoard();

            return;
        }

        if (selectedRow == row && selectedCol == col) {

            selectedRow = -1;
            selectedCol = -1;

            showInfo("Selection cleared.");
            drawBoard();

            return;
        }

        if (clickedPiece != null &&
                clickedPiece.getColor() == engine.getCurrentTurn()) {

            selectedRow = row;
            selectedCol = col;

            showInfo("Piece switched.");
            drawBoard();

            return;
        }

        Piece movingPiece =
                engine.getBoard().getPiece(selectedRow, selectedCol);

        PieceType promotion = PieceType.QUEEN;

        if (movingPiece != null &&
                movingPiece.getType() == PieceType.PAWN &&
                (row == 0 || row == 7)) {

            promotion = askPawnPromotion();
        }

        Move move = new Move(
            selectedRow,
            selectedCol,
            row,
            col,
            promotion
        );

        selectedRow = -1;
        selectedCol = -1;

        if (engine.makeMove(move)) {

            moveLog.add(move.toString());

            showInfo("Last move: " + move);

            afterMove();

        } else {

            showWarning("Illegal move! Try another move.");
            drawBoard();
        }
    }

    private PieceType askPawnPromotion() {

        List<String> choices =
                List.of("Queen", "Rook", "Bishop", "Knight");

        ChoiceDialog<String> dialog =
                new ChoiceDialog<>("Queen", choices);

        dialog.setTitle("Pawn Promotion");
        dialog.setHeaderText("Your pawn reached the final rank!");
        dialog.setContentText("Promote your pawn to:");

        String choice = dialog.showAndWait().orElse("Queen");

        switch (choice) {

            case "Rook":
                return PieceType.ROOK;

            case "Bishop":
                return PieceType.BISHOP;

            case "Knight":
                return PieceType.KNIGHT;

            default:
                return PieceType.QUEEN;
        }
    }

    private void afterMove() {

        drawBoard();
        updateTurnText();

        GameStatus status = engine.getStatus();

        if (status == GameStatus.WHITE_WINS) {
            endGame("White Wins!", "White won the chess game.");
            return;
        }

        if (status == GameStatus.BLACK_WINS) {
            endGame("Black Wins!", "Black won the chess game.");
            return;
        }

        if (status == GameStatus.DRAW) {
            endGame("Draw!", "The chess game ended in a draw.");
            return;
        }

        if (status == GameStatus.CHECK) {
            showWarning("Check! King is under attack.");
        }

        if (isComputerMode() &&
                engine.getCurrentTurn() == aiColor) {

            makeAIMove();
        }
    }

    private void makeAIMove() {

        if (gameEnded || aiThinking) {
            return;
        }

        aiThinking = true;

        updateTurnText();
        showInfo("Computer is thinking...");
        drawBoard();

        Board boardCopy = engine.getBoard().copy();

        Task<Move> task = new Task<>() {

            @Override
            protected Move call() {
                return aiPlayer.chooseMove(boardCopy, aiColor);
            }
        };

        task.setOnSucceeded(event -> {

            aiThinking = false;

            Move aiMove = task.getValue();

            if (aiMove == null) {
                afterMove();
                return;
            }

            if (engine.makeMove(aiMove)) {

                moveLog.add(aiMove.toString());

                showInfo("Computer played: " + aiMove);

                afterMove();

            } else {

                showWarning("Computer move could not be applied.");
                drawBoard();
            }
        });

        task.setOnFailed(event -> {

            aiThinking = false;

            showWarning("AI error: " +
                    task.getException().getMessage());

            task.getException().printStackTrace();
            drawBoard();
            updateTurnText();
        });

        Thread aiThread = new Thread(task);
        aiThread.setDaemon(true);
        aiThread.start();
    }

    private void updateTurnText() {

        if (whiteStatusLabel == null ||
                blackStatusLabel == null ||
                engine == null) {
            return;
        }

        if (aiThinking) {

            if (aiColor == model.Color.WHITE) {
                whiteStatusLabel.setText("AI Thinking...");
                blackStatusLabel.setText("Waiting...");
            } else {
                blackStatusLabel.setText("AI Thinking...");
                whiteStatusLabel.setText("Waiting...");
            }

            return;
        }

        if (engine.getCurrentTurn() == model.Color.WHITE) {

            whiteStatusLabel.setText(
                isComputerMode() && humanColor == model.Color.WHITE
                ? "Your Turn"
                : isComputerMode() ? "AI Turn" : "White's Turn"
            );

            blackStatusLabel.setText("Waiting...");

        } else {

            blackStatusLabel.setText(
                isComputerMode() && humanColor == model.Color.BLACK
                ? "Your Turn"
                : isComputerMode() ? "AI Turn" : "Black's Turn"
            );

            whiteStatusLabel.setText("Waiting...");
        }
    }

    private void endGame(String title, String detail) {

        if (gameEnded) {
            return;
        }

        gameEnded = true;
        aiThinking = false;

        if (resultTitleLabel != null) {
            resultTitleLabel.setText(title);
        }

        if (resultDetailLabel != null) {
            resultDetailLabel.setText(detail);
        }

        if (resultOverlay != null) {
            resultOverlay.setVisible(true);
            resultOverlay.setManaged(true);
        }

        String now = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        );

        String opponent = isComputerMode()
                ? "Minimax Bot"
                : "Player 2";

        String allMoves = moveLog.isEmpty()
                ? "No moves recorded"
                : String.join(", ", moveLog);

        GameSession.GAME_HISTORY.add(
            0,
            new GameSession.GameRecord(
                now,
                GameSession.gameMode,
                opponent,
                title,
                allMoves
            )
        );
    }

    @FXML
    private void handleShowSampleEnd() {
        endGame(
            "Match Finished (Demo)",
            "Result saved to Game History & Leaderboard."
        );
    }

    private void showInfo(String msg) {

        if (feedbackLabel != null) {

            feedbackLabel.setStyle(
                "-fx-background-color: #262421;" +
                "-fx-text-fill: #ebecd0;" +
                "-fx-font-size: 12px;" +
                "-fx-padding: 6 10;" +
                "-fx-background-radius: 6;"
            );

            feedbackLabel.setText(msg);
        }
    }

    private void showWarning(String msg) {

        if (feedbackLabel != null) {

            feedbackLabel.setStyle(
                "-fx-background-color: #3f2222;" +
                "-fx-text-fill: #fca5a5;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 12px;" +
                "-fx-padding: 6 10;" +
                "-fx-background-radius: 6;"
            );

            feedbackLabel.setText(msg);
        }
    }

    @FXML
    private void handleResetBoard() {
        resetGame();
    }

    @FXML
private void handleBackToMenu() throws IOException {
    ChessBoardApp.setRoot("main_menu");
}
}
