package com.chessgame;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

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

    private String[][] board = new String[SIZE][SIZE];
    private int selectedRow = -1;
    private int selectedCol = -1;
    private boolean whiteTurn = true;
    private boolean gameEnded = false;
    private List<String> moveLog = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            String player = (GameSession.playerName == null || GameSession.playerName.isBlank())
                    ? "Player" : GameSession.playerName;
            String mode = (GameSession.gameMode == null || GameSession.gameMode.isBlank())
                    ? "Human vs Human" : GameSession.gameMode;

            if (modeBadgeLabel != null) {
                modeBadgeLabel.setText("Mode: " + mode);
            }
            if (whitePlayerLabel != null) {
                whitePlayerLabel.setText(player + " (White)");
            }
            if (blackPlayerLabel != null) {
                if ("Human vs Computer".equals(mode)) {
                    blackPlayerLabel.setText("Computer — Minimax (Black)");
                } else {
                    blackPlayerLabel.setText("Player 2 (Black)");
                }
            }

            setupPieces();
            updateTurnText();
            drawBoard();
        } catch (Exception ex) {
            if (feedbackLabel != null) {
                feedbackLabel.setText("Board init error: " + ex.getMessage());
            }
        }
    }

    private void setupPieces() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c] = "";
            }
        }

        board[0] = new String[]{"♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜"};
        for (int c = 0; c < SIZE; c++) {
            board[1][c] = "♟";
        }

        for (int c = 0; c < SIZE; c++) {
            board[6][c] = "♙";
        }
        board[7] = new String[]{"♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖"};

        selectedRow = -1;
        selectedCol = -1;
        whiteTurn = true;
        gameEnded = false;
        moveLog.clear();

        if (resultOverlay != null) {
            resultOverlay.setVisible(false);
            resultOverlay.setManaged(false);
        }
        showInfo("White to move. Select a piece.");
    }

    private void drawBoard() {
        if (chessGrid == null) {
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

                String color = ((row + col) % 2 == 0) ? LIGHT_COLOR : GREEN_COLOR;
                if (row == selectedRow && col == selectedCol) {
                    color = SELECTED_COLOR;
                }
                square.setStyle("-fx-background-color: " + color + "; -fx-cursor: hand;");

                String piece = board[row][col];
                if (!piece.isEmpty()) {
                    Label pieceLabel = new Label(piece);
                    boolean white = isWhitePiece(piece);

                    DropShadow outline = new DropShadow();
                    outline.setRadius(2.5);
                    outline.setSpread(0.75);

                    if (white) {
                        outline.setColor(Color.web("#141414"));
                        pieceLabel.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
                    } else {
                        outline.setColor(Color.web("#ebecd0", 0.35));
                        pieceLabel.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #111111;");
                    }

                    pieceLabel.setEffect(outline);
                    square.getChildren().add(pieceLabel);
                }

                final int r = row;
                final int c = col;
                square.setOnMouseClicked(e -> handleSquareClick(r, c));

                chessGrid.add(square, col, row);
            }
        }
    }

    private void handleSquareClick(int row, int col) {
        if (gameEnded) {
            return;
        }

        String clickedPiece = board[row][col];

        if (selectedRow == -1) {
            if (clickedPiece.isEmpty()) {
                return;
            }
            if (!canMoveThisPiece(clickedPiece)) {
                showWarning("Abhi " + (whiteTurn ? "White" : "Black") + " ki turn hai!");
                return;
            }
            selectedRow = row;
            selectedCol = col;
            showInfo("Piece selected. Choose destination square.");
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

        if (!clickedPiece.isEmpty() && canMoveThisPiece(clickedPiece)) {
            selectedRow = row;
            selectedCol = col;
            showInfo("Piece switched.");
            drawBoard();
            return;
        }

        if (!isValidMove(selectedRow, selectedCol, row, col)) {
            showWarning("Illegal move! Is piece ke liye yeh chaal allowed nahi hai.");
            return;
        }

        String movingPiece = board[selectedRow][selectedCol];
        String capturedPiece = board[row][col];

        board[row][col] = movingPiece;
        board[selectedRow][selectedCol] = "";

        String notation = movingPiece + " " + toSquareName(selectedRow, selectedCol) + "→" + toSquareName(row, col);
        moveLog.add(notation);

        if (movingPiece.equals("♙") && row == 0) {
            board[row][col] = askPawnPromotion(true);
        } else if (movingPiece.equals("♟") && row == 7) {
            board[row][col] = askPawnPromotion(false);
        }

        selectedRow = -1;
        selectedCol = -1;

        if ("♚".equals(capturedPiece)) {
            endGame("White Wins!", GameSession.playerName + " won by capturing the King (+3 pts)");
            drawBoard();
            return;
        } else if ("♔".equals(capturedPiece)) {
            endGame("Black Wins!", "Opponent won the match (0 pts)");
            drawBoard();
            return;
        }

        whiteTurn = !whiteTurn;
        updateTurnText();
        showInfo("Last move: " + notation);
        drawBoard();
    }

    private String askPawnPromotion(boolean white) {
        List<String> choices = List.of("Queen", "Rook", "Bishop", "Knight");
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Queen", choices);
        dialog.setTitle("Pawn Promotion");
        dialog.setHeaderText("Your Pawn reached the final rank!");
        dialog.setContentText("Promote Pawn to:");

        Optional<String> result = dialog.showAndWait();
        String choice = result.orElse("Queen");

        if (white) {
            switch (choice) {
                case "Rook": return "♖";
                case "Bishop": return "♗";
                case "Knight": return "♘";
                default: return "♕";
            }
        } else {
            switch (choice) {
                case "Rook": return "♜";
                case "Bishop": return "♝";
                case "Knight": return "♞";
                default: return "♛";
            }
        }
    }

    public void endGame(String title, String detail) {
        gameEnded = true;
        if (resultTitleLabel != null) resultTitleLabel.setText(title);
        if (resultDetailLabel != null) resultDetailLabel.setText(detail);
        if (resultOverlay != null) {
            resultOverlay.setVisible(true);
            resultOverlay.setManaged(true);
        }

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String opponent = "Human vs Computer".equals(GameSession.gameMode) ? "Minimax Bot" : "Player 2";
        String allMoves = moveLog.isEmpty() ? "No moves recorded" : String.join(", ", moveLog);

        GameSession.GAME_HISTORY.add(0, new GameSession.GameRecord(
            now, GameSession.gameMode, opponent, title, allMoves
        ));
    }

    @FXML
    private void handleShowSampleEnd() {
        endGame("Match Finished (Demo)", "Result saved to Game History & Leaderboard.");
    }

    private String toSquareName(int row, int col) {
        char file = (char) ('a' + col);
        int rank = 8 - row;
        return "" + file + rank;
    }

    private void showInfo(String msg) {
        if (feedbackLabel != null) {
            feedbackLabel.setStyle("-fx-background-color: #262421; -fx-text-fill: #ebecd0; -fx-font-size: 12px; -fx-padding: 6 10; -fx-background-radius: 6;");
            feedbackLabel.setText(msg);
        }
    }

    private void showWarning(String msg) {
        if (feedbackLabel != null) {
            feedbackLabel.setStyle("-fx-background-color: #3f2222; -fx-text-fill: #fca5a5; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 6 10; -fx-background-radius: 6;");
            feedbackLabel.setText(msg);
        }
    }

    private boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
        String piece = board[fromRow][fromCol];
        String target = board[toRow][toCol];

        if (piece.isEmpty()) return false;
        if (!target.isEmpty() && isWhitePiece(piece) == isWhitePiece(target)) return false;

        boolean white = isWhitePiece(piece);

        switch (piece) {
            case "♙": case "♟":
                return isValidPawnMove(fromRow, fromCol, toRow, toCol, white, target);
            case "♖": case "♜":
                return isStraightClear(fromRow, fromCol, toRow, toCol);
            case "♗": case "♝":
                return isDiagonalClear(fromRow, fromCol, toRow, toCol);
            case "♕": case "♛":
                return isStraightClear(fromRow, fromCol, toRow, toCol) || isDiagonalClear(fromRow, fromCol, toRow, toCol);
            case "♘": case "♞":
                int dRow = Math.abs(toRow - fromRow);
                int dCol = Math.abs(toCol - fromCol);
                return (dRow == 2 && dCol == 1) || (dRow == 1 && dCol == 2);
            case "♔": case "♚":
                int kRow = Math.abs(toRow - fromRow);
                int kCol = Math.abs(toCol - fromCol);
                return kRow <= 1 && kCol <= 1 && (kRow + kCol > 0);
            default:
                return false;
        }
    }

    private boolean isValidPawnMove(int fromRow, int fromCol, int toRow, int toCol, boolean white, String target) {
        int direction = white ? -1 : 1;
        int startRow = white ? 6 : 1;

        if (toCol == fromCol && toRow == fromRow + direction && target.isEmpty()) {
            return true;
        }
        if (toCol == fromCol && fromRow == startRow && toRow == fromRow + (2 * direction)) {
            int middleRow = fromRow + direction;
            if (board[middleRow][fromCol].isEmpty() && target.isEmpty()) {
                return true;
            }
        }
        if (Math.abs(toCol - fromCol) == 1 && toRow == fromRow + direction && !target.isEmpty()) {
            return isWhitePiece(target) != white;
        }
        return false;
    }

    private boolean isStraightClear(int fromRow, int fromCol, int toRow, int toCol) {
        if (fromRow != toRow && fromCol != toCol) return false;
        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);
        int r = fromRow + rowStep;
        int c = fromCol + colStep;
        while (r != toRow || c != toCol) {
            if (!board[r][c].isEmpty()) return false;
            r += rowStep;
            c += colStep;
        }
        return true;
    }

    private boolean isDiagonalClear(int fromRow, int fromCol, int toRow, int toCol) {
        int dRow = Math.abs(toRow - fromRow);
        int dCol = Math.abs(toCol - fromCol);
        if (dRow != dCol || dRow == 0) return false;
        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);
        int r = fromRow + rowStep;
        int c = fromCol + colStep;
        while (r != toRow && c != toCol) {
            if (!board[r][c].isEmpty()) return false;
            r += rowStep;
            c += colStep;
        }
        return true;
    }

    private boolean isWhitePiece(String piece) {
        return "♙♖♘♗♕♔".contains(piece);
    }

    private boolean canMoveThisPiece(String piece) {
        return whiteTurn ? isWhitePiece(piece) : !isWhitePiece(piece);
    }

    private void updateTurnText() {
        if (whiteStatusLabel == null || blackStatusLabel == null) return;
        if (whiteTurn) {
            whiteStatusLabel.setText("Your Turn (White)");
            blackStatusLabel.setText("Waiting...");
        } else {
            whiteStatusLabel.setText("Waiting...");
            blackStatusLabel.setText("Black's Turn");
        }
    }

    @FXML
    private void handleResetBoard() {
        setupPieces();
        updateTurnText();
        drawBoard();
    }

    @FXML
    private void handleBackToMenu() throws IOException {
        App.setRoot("main_menu");
    }
}