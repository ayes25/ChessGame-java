package gui;

import ai.AIPlayer;
import db.GameDAO;
import engine.GameEngine;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.GameStatus;
import model.Move;
import model.Piece;
import model.PieceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class IntegratedBoardView {

    private final GameEngine engine;
    private final AIPlayer aiPlayer;
    private final boolean isVsAI;

    private final BorderPane root;
    private final GridPane boardGrid;
    private final StackPane[][] cellPanes = new StackPane[8][8];
    private final Label statusLabel;
    private final Label turnLabel;

    private int selectedRow = -1;
    private int selectedCol = -1;
    private List<Move> legalMovesForSelected = new ArrayList<>();
    private boolean resultSaved = false;

    public IntegratedBoardView() {
        this.engine = new GameEngine();
        this.isVsAI = "Human vs Computer".equalsIgnoreCase(GameSession.gameMode);
        this.aiPlayer = isVsAI ? new AIPlayer(3) : null;

        this.root = new BorderPane();
        this.root.setStyle("-fx-background-color: #1e1c1a;");
        this.root.setPadding(new Insets(16));

        // Top Bar
        Button backBtn = App.styledButton("← Menu", "#3a3734");
        backBtn.setOnAction(e -> App.showMainMenu());

        Label modeBadge = new Label(GameSession.gameMode);
        modeBadge.setStyle("-fx-text-fill: #ebecd0; -fx-font-size: 16px; -fx-font-weight: bold;");

        turnLabel = new Label("Turn: WHITE");
        turnLabel.setStyle("-fx-text-fill: #86efac; -fx-font-size: 15px; -fx-font-weight: bold;");

        HBox topBar = new HBox(20, backBtn, modeBadge, turnLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 12, 0));
        root.setTop(topBar);

        // Center 8x8 Chessboard
        boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        buildBoardCells();
        root.setCenter(boardGrid);

        // Bottom Status Bar
        statusLabel = new Label("Select a White piece to begin.");
        statusLabel.setStyle("-fx-text-fill: #ebecd0; -fx-font-size: 14px; -fx-padding: 12 0 0 0;");
        HBox bottomBar = new HBox(statusLabel);
        bottomBar.setAlignment(Pos.CENTER);
        root.setBottom(bottomBar);

        refreshBoard();
    }

    public BorderPane getRoot() {
        return root;
    }

    private void buildBoardCells() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                StackPane cell = new StackPane();
                cell.setPrefSize(68, 68);
                final int r = row;
                final int c = col;
                cell.setOnMouseClicked(e -> handleSquareClick(r, c));
                cellPanes[row][col] = cell;
                boardGrid.add(cell, col, row);
            }
        }
    }

    private void handleSquareClick(int row, int col) {
        if (engine.isGameOver()) {
            return;
        }
        if (isVsAI && engine.getCurrentTurn() == model.Color.BLACK) {
            return;
        }

        // Check if clicked square is a valid destination for currently selected piece
        if (selectedRow != -1 && selectedCol != -1) {
            Move chosenMove = findMoveTo(row, col);
            if (chosenMove != null) {
                executeMoveAndAdvance(chosenMove);
                return;
            }
        }

        // Otherwise, select a piece belonging to the current player
        Piece clickedPiece = engine.getBoard().getPiece(row, col);
        if (clickedPiece != null && clickedPiece.getColor() == engine.getCurrentTurn()) {
            selectedRow = row;
            selectedCol = col;
            legalMovesForSelected = engine.getLegalMoves(row, col);
            if (legalMovesForSelected.isEmpty()) {
                showWarning("No legal moves for that piece.");
            } else {
                showInfo("Selected " + clickedPiece.getType() + ". Choose a highlighted square.");
            }
        } else {
            clearSelection();
            if (clickedPiece != null) {
                showWarning("It is " + engine.getCurrentTurn() + "'s turn!");
            }
        }
        refreshBoard();
    }

    private void executeMoveAndAdvance(Move move) {
        // Handle Pawn Promotion choice if applicable
        Piece movingPiece = engine.getBoard().getPiece(move.getFromRow(), move.getFromCol());
        if (movingPiece != null && movingPiece.getType() == PieceType.PAWN) {
            boolean reachesEnd = (movingPiece.getColor() == model.Color.WHITE && move.getToRow() == 0)
                    || (movingPiece.getColor() == model.Color.BLACK && move.getToRow() == 7);
            if (reachesEnd && move.getPromotionType() == null) {
                PieceType promo = askPromotionPiece();
                move = new Move(move.getFromRow(), move.getFromCol(), move.getToRow(), move.getToCol(), promo);
            }
        }

        boolean success = engine.makeMove(move);
        clearSelection();
        refreshBoard();

        if (!success) {
            showWarning("Illegal move! Your king would be in check.");
            return;
        }

        updateGameStatus();

        // Trigger Minimax AI turn if Human vs Computer and game is still active
        if (!engine.isGameOver() && isVsAI && engine.getCurrentTurn() == model.Color.BLACK) {
            turnLabel.setText("Turn: BLACK (AI Thinking...)");
            PauseTransition pause = new PauseTransition(Duration.millis(250));
            pause.setOnFinished(ev -> {
                Move aiMove = aiPlayer.chooseMove(engine.getBoard(), model.Color.BLACK);
                if (aiMove != null) {
                    engine.makeMove(aiMove);
                }
                refreshBoard();
                updateGameStatus();
            });
            pause.play();
        }
    }

    private PieceType askPromotionPiece() {
        List<PieceType> choices = List.of(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);
        ChoiceDialog<PieceType> dialog = new ChoiceDialog<>(PieceType.QUEEN, choices);
        dialog.setTitle("Pawn Promotion");
        dialog.setHeaderText("Promote your pawn!");
        dialog.setContentText("Choose piece:");
        Optional<PieceType> result = dialog.showAndWait();
        return result.orElse(PieceType.QUEEN);
    }

    private void updateGameStatus() {
        model.Color turn = engine.getCurrentTurn();
        turnLabel.setText("Turn: " + turn);

        if (engine.isGameOver()) {
            if (!resultSaved) {
                resultSaved = true;
                recordMatchResult();
            }
        } else if (engine.getStatus() == GameStatus.CHECK) {
            showWarning("CHECK! " + turn + " King is under attack!");
        } else {
            showInfo(turn + " to move.");
        }
    }

    private void recordMatchResult() {
        int whiteScore = engine.getScore(model.Color.WHITE);
        String resultText;
        String popupTitle;
        String popupSubtitle;
        String accentColor;
        boolean isCelebration = false;

        if (whiteScore == 3) {
            resultText = "Win (+3 pts)";
            popupTitle = isVsAI ? "🎉 YOU WON! 🎉" : "🎉 WHITE WINS! 🎉";
            popupSubtitle = "Checkmate! +3 Points added to your score.";
            accentColor = "#22c55e";
            isCelebration = true;
        } else if (whiteScore == 1) {
            resultText = "Draw (+1 pt)";
            popupTitle = "🤝 MATCH DRAWN! 🤝";
            popupSubtitle = "Stalemate / Draw! +1 Point added to your score.";
            accentColor = "#eab308";
        } else {
            resultText = "Loss (0 pts)";
            popupTitle = isVsAI ? "💀 YOU LOST! 💀" : "🏆 BLACK WINS! 🏆";
            popupSubtitle = isVsAI
                    ? "Minimax AI Checkmated you! (0 Points)"
                    : "Black Checkmated White! (0 Points for White)";
            accentColor = "#ef4444";
        }

        String opponent = isVsAI ? "Minimax Bot" : "Player 2";
        boolean saved = GameDAO.saveCompletedGame(
                GameSession.currentPlayerId,
                GameSession.gameMode,
                opponent,
                resultText,
                whiteScore,
                engine.getMoveHistory()
        );

        String dbNote = saved
                ? "✔ Result & moves saved to SQLite Database"
                : "⚠ Warning: Could not save to database";

        if (saved) {
            showInfo("Match Over! " + resultText + " — Saved!");
        } else {
            showWarning("Match Over! " + resultText + " — DB Save Error.");
        }

        final boolean celebrate = isCelebration;
        Platform.runLater(() -> showGameOverPopup(popupTitle, popupSubtitle, dbNote, accentColor, celebrate));
    }

    private void showGameOverPopup(String titleText, String subtitleText, String dbNote,
                                   String accentColor, boolean withFireworks) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Match Result");
        dialog.setResizable(false);

        Pane particleLayer = new Pane();
        particleLayer.setMouseTransparent(true);

        Label titleLbl = new Label(titleText);
        titleLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Label subLbl = new Label(subtitleText);
        subLbl.setWrapText(true);
        subLbl.setAlignment(Pos.CENTER);
        subLbl.setStyle("-fx-font-size: 15px; -fx-text-fill: #ebecd0; -fx-font-weight: bold;");

        Label dbLbl = new Label(dbNote);
        dbLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #a8a29e;");

        Button playAgainBtn = App.styledButton("↻ Play Again", "#739552");
        playAgainBtn.setOnAction(e -> {
            dialog.close();
            App.showChessBoard();
        });

        Button menuBtn = App.styledButton("⌂ Main Menu", "#3a3734");
        menuBtn.setOnAction(e -> {
            dialog.close();
            App.showMainMenu();
        });

        HBox btnRow = new HBox(14, playAgainBtn, menuBtn);
        btnRow.setAlignment(Pos.CENTER);

        VBox content = new VBox(16, titleLbl, subLbl, dbLbl, btnRow);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(30));

        StackPane stack = new StackPane(content, particleLayer);
        stack.setStyle("-fx-background-color: #1e1c1a; -fx-border-color: " + accentColor + "; -fx-border-width: 3;");

        Scene scene = new Scene(stack, 450, 270);
        dialog.setScene(scene);

        if (withFireworks) {
            dialog.setOnShown(ev -> launchConfetti(particleLayer, 450, 270));
        }

        dialog.showAndWait();
    }

    private void launchConfetti(Pane layer, double width, double height) {
        Random rand = new Random();
        Color[] colors = {
            Color.GOLD,
            Color.LIMEGREEN,
            Color.DEEPSKYBLUE,
            Color.HOTPINK,
            Color.ORANGE,
            Color.WHITE
        };

        for (int i = 0; i < 65; i++) {
            Circle spark = new Circle(3 + rand.nextDouble() * 3.5);
            spark.setFill(colors[rand.nextInt(colors.length)]);
            double startX = width / 2.0 + (rand.nextDouble() - 0.5) * 60;
            double startY = height / 2.0;
            spark.setCenterX(startX);
            spark.setCenterY(startY);
            layer.getChildren().add(spark);

            double angle = rand.nextDouble() * 2 * Math.PI;
            double distance = 90 + rand.nextDouble() * 140;
            double endX = Math.cos(angle) * distance;
            double endY = Math.sin(angle) * distance + 40;

            TranslateTransition move = new TranslateTransition(
                    Duration.millis(900 + rand.nextInt(600)), spark);
            move.setByX(endX);
            move.setByY(endY);

            FadeTransition fade = new FadeTransition(
                    Duration.millis(1200), spark);
            fade.setFromValue(1.0);
            fade.setToValue(0.0);

            ParallelTransition burst = new ParallelTransition(move, fade);
            burst.setDelay(Duration.millis(rand.nextInt(250)));
            burst.play();
        }
    }

    private void refreshBoard() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                StackPane cell = cellPanes[row][col];
                cell.getChildren().clear();

                boolean isLight = (row + col) % 2 == 0;
                String baseColor = isLight ? "#ebecd0" : "#739552";

                if (row == selectedRow && col == selectedCol) {
                    baseColor = "#f6f669";
                } else if (isLegalDestination(row, col)) {
                    baseColor = isLight ? "#baca44" : "#829769";
                }

                cell.setStyle("-fx-background-color: " + baseColor + ";");

                Piece piece = engine.getBoard().getPiece(row, col);
                if (piece != null) {
                    Label pieceLbl = new Label(getUnicodeSymbol(piece));
                    pieceLbl.setStyle("-fx-font-size: 40px; -fx-text-fill: "
                            + (piece.getColor() == model.Color.WHITE ? "#ffffff" : "#111111")
                            + "; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 2, 0.5, 0, 1);");
                    cell.getChildren().add(pieceLbl);
                } else if (isLegalDestination(row, col)) {
                    Circle dot = new Circle(9, Color.rgb(30, 28, 26, 0.35));
                    cell.getChildren().add(dot);
                }
            }
        }
    }

    private boolean isLegalDestination(int row, int col) {
        for (Move m : legalMovesForSelected) {
            if (m.getToRow() == row && m.getToCol() == col) {
                return true;
            }
        }
        return false;
    }

    private Move findMoveTo(int row, int col) {
        for (Move m : legalMovesForSelected) {
            if (m.getToRow() == row && m.getToCol() == col) {
                return m;
            }
        }
        return null;
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        legalMovesForSelected.clear();
    }

    private void showInfo(String msg) {
        statusLabel.setStyle("-fx-text-fill: #86efac; -fx-font-size: 14px; -fx-padding: 12 0 0 0;");
        statusLabel.setText(msg);
    }

    private void showWarning(String msg) {
        statusLabel.setStyle("-fx-text-fill: #fca5a5; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 0 0 0;");
        statusLabel.setText(msg);
    }

    private String getUnicodeSymbol(Piece piece) {
        boolean white = piece.getColor() == model.Color.WHITE;
        return switch (piece.getType()) {
            case KING -> white ? "♔" : "♚";
            case QUEEN -> white ? "♕" : "♛";
            case ROOK -> white ? "♖" : "♜";
            case BISHOP -> white ? "♗" : "♝";
            case KNIGHT -> white ? "♘" : "♞";
            case PAWN -> white ? "♙" : "♟";
        };
    }
}