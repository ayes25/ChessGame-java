package gui;

import ai.AIPlayer;
import engine.GameEngine;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import model.Board;
import model.GameStatus;
import model.Move;
import model.Piece;
import model.PieceType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class IntegratedBoardView {

    private static final int SIZE = 8;
    private static final String LIGHT_COLOR = "#ebecd0";
    private static final String GREEN_COLOR = "#739552";
    private static final String SELECTED_COLOR = "#f5f682";
    private static final String LAST_MOVE_COLOR = "#bacb44";

    private final GameEngine engine = new GameEngine();
    private final AIPlayer aiPlayer = new AIPlayer(3);
    private final boolean isVsAI = "Human vs Computer".equals(GameSession.gameMode);

    private final VBox root = new VBox(12);
    private final GridPane chessGrid = new GridPane();
    private final Label turnLabel = new Label();
    private final Label feedbackLabel = new Label();

    private int selectedRow = -1;
    private int selectedCol = -1;
    private List<Move> currentLegalMoves = new ArrayList<>();
    private boolean aiThinking = false;

    public IntegratedBoardView() {
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #1e1c1a;");

        String blackName = isVsAI ? "Computer — Minimax AI (Black)" : "Player 2 (Black)";
        Label topBar = new Label("Mode: " + GameSession.gameMode + "   |   " + GameSession.playerName + " (White) vs " + blackName);
        topBar.setStyle("-fx-text-fill: #a8a29e; -fx-font-size: 12px;");

        turnLabel.setStyle("-fx-text-fill: #ebecd0; -fx-font-size: 16px; -fx-font-weight: bold;");

        chessGrid.setAlignment(Pos.CENTER);

        feedbackLabel.setMaxWidth(480);
        feedbackLabel.setAlignment(Pos.CENTER);
        showInfo("White to move. Click a piece to see legal moves.");

        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER);
        Button resetBtn = App.styledButton("↻ New Match", "#739552");
        resetBtn.setOnAction(e -> {
            if (aiThinking) return;
            engine.resetGame();
            selectedRow = -1;
            selectedCol = -1;
            currentLegalMoves.clear();
            showInfo("Board reset. White to move.");
            refreshUI();
        });

        Button menuBtn = App.styledButton("← Main Menu", "#3a3734");
        menuBtn.setOnAction(e -> App.showMainMenu());

        controls.getChildren().addAll(resetBtn, menuBtn);

        root.getChildren().addAll(topBar, turnLabel, chessGrid, feedbackLabel, controls);
        refreshUI();
    }

    public VBox getRoot() {
        return root;
    }

    private void refreshUI() {
        updateTurnHeader();
        drawBoard();
    }

    private void updateTurnHeader() {
        GameStatus status = engine.getStatus();
        if (status == GameStatus.WHITE_WINS) {
            turnLabel.setText("🏆 CHECKMATE — White Wins!");
        } else if (status == GameStatus.BLACK_WINS) {
            turnLabel.setText("🏆 CHECKMATE — Black Wins!");
        } else if (status == GameStatus.DRAW) {
            turnLabel.setText("🤝 DRAW — Stalemate!");
        } else if (status == GameStatus.CHECK) {
            turnLabel.setText("⚠️ CHECK! " + engine.getCurrentTurn() + " to move");
        } else {
            turnLabel.setText(aiThinking ? "🤖 AI is thinking..." : engine.getCurrentTurn() + "'s Turn");
        }
    }

    private void drawBoard() {
        chessGrid.getChildren().clear();
        Board board = engine.getBoard();
        Move lastMove = board.getLastMove();

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                StackPane square = new StackPane();
                square.setPrefSize(58, 58);
                square.setMinSize(58, 58);
                square.setMaxSize(58, 58);
                square.setAlignment(Pos.CENTER);

                String bg = ((row + col) % 2 == 0) ? LIGHT_COLOR : GREEN_COLOR;
                if (lastMove != null && ((lastMove.getFromRow() == row && lastMove.getFromCol() == col)
                        || (lastMove.getToRow() == row && lastMove.getToCol() == col))) {
                    bg = LAST_MOVE_COLOR;
                }
                if (row == selectedRow && col == selectedCol) {
                    bg = SELECTED_COLOR;
                }
                square.setStyle("-fx-background-color: " + bg + "; -fx-cursor: hand;");

                Piece piece = board.getPiece(row, col);
                if (piece != null) {
                    Label pieceLabel = new Label(getUnicodeSymbol(piece));
                    boolean isWhite = (piece.getColor() == model.Color.WHITE);

                    DropShadow outline = new DropShadow();
                    outline.setRadius(2.5);
                    outline.setSpread(0.75);

                    if (isWhite) {
                        outline.setColor(Color.web("#141414"));
                        pieceLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
                    } else {
                        outline.setColor(Color.web("#ebecd0", 0.35));
                        pieceLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #111111;");
                    }
                    pieceLabel.setEffect(outline);
                    square.getChildren().add(pieceLabel);
                }

                // Highlight valid destination squares from GameEngine
                final int r = row;
                final int c = col;
                boolean isLegalTarget = currentLegalMoves.stream()
                        .anyMatch(m -> m.getToRow() == r && m.getToCol() == c);
                if (isLegalTarget) {
                    Circle dot = new Circle(piece == null ? 9 : 24);
                    dot.setFill(piece == null ? Color.web("#141414", 0.28) : Color.TRANSPARENT);
                    if (piece != null) {
                        dot.setStroke(Color.web("#dc2626", 0.8));
                        dot.setStrokeWidth(3.5);
                    }
                    square.getChildren().add(dot);
                }

                square.setOnMouseClicked(e -> handleSquareClick(r, c));
                chessGrid.add(square, col, row);
            }
        }
    }

    private void handleSquareClick(int row, int col) {
        if (engine.isGameOver() || aiThinking) return;
        if (isVsAI && engine.getCurrentTurn() == model.Color.BLACK) return;

        Board board = engine.getBoard();
        Piece clicked = board.getPiece(row, col);

        // Select or switch friendly piece
        if (clicked != null && clicked.getColor() == engine.getCurrentTurn()) {
            if (selectedRow == row && selectedCol == col) {
                selectedRow = -1;
                selectedCol = -1;
                currentLegalMoves.clear();
                showInfo("Selection cleared.");
            } else {
                selectedRow = row;
                selectedCol = col;
                currentLegalMoves = engine.getLegalMoves(row, col);
                showInfo(clicked.getType() + " selected (" + currentLegalMoves.size() + " legal moves).");
            }
            refreshUI();
            return;
        }

        // Attempt move to clicked destination
        if (selectedRow != -1) {
            Optional<Move> chosen = currentLegalMoves.stream()
                    .filter(m -> m.getToRow() == row && m.getToCol() == col)
                    .findFirst();

            if (chosen.isEmpty()) {
                showWarning("Illegal move! Pick one of the highlighted squares.");
                return;
            }

            Move moveToPlay = chosen.get();
            Piece movingPiece = board.getPiece(selectedRow, selectedCol);

            // Check Pawn Promotion
            if (movingPiece != null && movingPiece.getType() == PieceType.PAWN && (row == 0 || row == 7)) {
                PieceType promoType = askPromotionChoice();
                moveToPlay = new Move(selectedRow, selectedCol, row, col, promoType);
            }

            if (engine.makeMove(moveToPlay)) {
                selectedRow = -1;
                selectedCol = -1;
                currentLegalMoves.clear();
                showInfo("Played: " + moveToPlay);
                refreshUI();

                if (engine.isGameOver()) {
                    recordMatchResult();
                    return;
                }

                // Trigger Minahil's AIPlayer if Human vs Computer
                if (isVsAI && engine.getCurrentTurn() == model.Color.BLACK) {
                    triggerAIMove();
                }
            }
        }
    }

    private void triggerAIMove() {
        aiThinking = true;
        refreshUI();

        new Thread(() -> {
            Move aiMove = aiPlayer.chooseMove(engine.getBoard(), model.Color.BLACK);
            Platform.runLater(() -> {
                aiThinking = false;
                if (aiMove != null && engine.makeMove(aiMove)) {
                    showInfo("AI played: " + aiMove);
                }
                refreshUI();
                if (engine.isGameOver()) {
                    recordMatchResult();
                }
            });
        }).start();
    }

    private PieceType askPromotionChoice() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Queen", List.of("Queen", "Rook", "Bishop", "Knight"));
        dialog.setTitle("Pawn Promotion");
        dialog.setHeaderText("Promote your Pawn:");
        String choice = dialog.showAndWait().orElse("Queen");
        switch (choice) {
            case "Rook": return PieceType.ROOK;
            case "Bishop": return PieceType.BISHOP;
            case "Knight": return PieceType.KNIGHT;
            default: return PieceType.QUEEN;
        }
    }

    private void recordMatchResult() {
        int whiteScore = engine.getScore(model.Color.WHITE);
        String resultText;
        if (whiteScore == 3) {
            resultText = "Win (+3 pts)";
        } else if (whiteScore == 1) {
            resultText = "Draw (+1 pt)";
        } else {
            resultText = "Loss (0 pts)";
        }

        String opponent = isVsAI ? "Minimax Bot" : "Player 2";
        boolean saved = db.GameDAO.saveCompletedGame(
                GameSession.currentPlayerId,
                GameSession.gameMode,
                opponent,
                resultText,
                whiteScore,
                engine.getMoveHistory()
        );

        if (saved) {
            showInfo("Match Over! " + resultText + " — Saved to SQLite Database!");
        } else {
            showWarning("Match Over! " + resultText + " — Warning: Could not save to database.");
        }
    }

    private String getUnicodeSymbol(Piece piece) {
        boolean w = (piece.getColor() == model.Color.WHITE);
        switch (piece.getType()) {
            case KING:   return w ? "♔" : "♚";
            case QUEEN:  return w ? "♕" : "♛";
            case ROOK:   return w ? "♖" : "♜";
            case BISHOP: return w ? "♗" : "♝";
            case KNIGHT: return w ? "♘" : "♞";
            default:     return w ? "♙" : "♟";
        }
    }

    private void showInfo(String msg) {
        feedbackLabel.setStyle("-fx-background-color: #262421; -fx-text-fill: #ebecd0; -fx-font-size: 12px; -fx-padding: 7 12; -fx-background-radius: 6;");
        feedbackLabel.setText(msg);
    }

    private void showWarning(String msg) {
        feedbackLabel.setStyle("-fx-background-color: #3f2222; -fx-text-fill: #fca5a5; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 7 12; -fx-background-radius: 6;");
        feedbackLabel.setText(msg);
    }
}