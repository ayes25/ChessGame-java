package gui;

import db.GameDAO;
import db.PlayerDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Chess Game — Engine + Minimax AI + SQLite");
        showLogin();
        primaryStage.show();
    }

    // 1. LOGIN & REGISTRATION SCREEN (FR-01 to FR-05, NFR-04)
    public static void showLogin() {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #1e1c1a;");

        Label title = new Label("♔ CHESS ARENA");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #ebecd0;");

        Label sub = new Label("Sign in or create a new player account");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #a8a29e;");

        TextField userField = new TextField();
        userField.setPromptText("Username (unique)");
        userField.setMaxWidth(290);
        userField.setStyle("-fx-background-color: #2c2926; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 6;");

        TextField displayField = new TextField();
        displayField.setPromptText("Display Name (only for Sign Up)");
        displayField.setMaxWidth(290);
        displayField.setStyle("-fx-background-color: #2c2926; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 6;");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password (min 4 chars)");
        passField.setMaxWidth(290);
        passField.setStyle("-fx-background-color: #2c2926; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 6;");

        Label statusLbl = new Label();
        statusLbl.setWrapText(true);
        statusLbl.setMaxWidth(320);
        statusLbl.setAlignment(Pos.CENTER);
        statusLbl.setStyle("-fx-text-fill: #fca5a5; -fx-font-size: 12px;");

        Button loginBtn = styledButton("Sign In", "#739552");
        loginBtn.setMaxWidth(290);
        loginBtn.setOnAction(e -> {
            String u = userField.getText().trim();
            String p = passField.getText();
            if (u.isEmpty() || p.isEmpty()) {
                statusLbl.setStyle("-fx-text-fill: #fca5a5; -fx-font-size: 12px;");
                statusLbl.setText("Please enter both username and password.");
                return;
            }
            if (PlayerDAO.loginPlayer(u, p)) {
                showMainMenu();
            } else {
                statusLbl.setStyle("-fx-text-fill: #fca5a5; -fx-font-size: 12px;");
                statusLbl.setText("Invalid credentials. Please try again.");
            }
        });

        Button regBtn = styledButton("Create New Account", "#4a6633");
        regBtn.setMaxWidth(290);
        regBtn.setOnAction(e -> {
            String res = PlayerDAO.registerPlayer(userField.getText(), displayField.getText(), passField.getText());
            if ("SUCCESS".equals(res)) {
                statusLbl.setStyle("-fx-text-fill: #86efac; -fx-font-size: 12px;");
                statusLbl.setText("Account created! Click 'Sign In' to enter.");
            } else {
                statusLbl.setStyle("-fx-text-fill: #fca5a5; -fx-font-size: 12px;");
                statusLbl.setText(res);
            }
        });

        root.getChildren().addAll(title, sub, userField, displayField, passField, statusLbl, loginBtn, regBtn);
        primaryStage.setScene(new Scene(root, 620, 720));
    }

    // 2. MAIN MENU SCREEN (FR-06, FR-07)
    public static void showMainMenu() {
        VBox root = new VBox(16);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(36));
        root.setStyle("-fx-background-color: #1e1c1a;");

        Label welcome = new Label("Welcome, " + GameSession.playerName + "!");
        welcome.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #ebecd0;");

        Label sub = new Label("Logged in as @" + GameSession.username);
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #a8a29e;");

        Button pvpBtn = styledButton("⚔  Human vs Human", "#739552");
        pvpBtn.setMaxWidth(300);
        pvpBtn.setOnAction(e -> {
            GameSession.gameMode = "Human vs Human";
            showChessBoard();
        });

        Button aiBtn = styledButton("🤖  Human vs Computer (Minimax AI)", "#5b7c3e");
        aiBtn.setMaxWidth(300);
        aiBtn.setOnAction(e -> {
            GameSession.gameMode = "Human vs Computer";
            showChessBoard();
        });

        Button lbBtn = styledButton("🏆  Leaderboard (3 / 1 / 0 Pts)", "#3a3734");
        lbBtn.setMaxWidth(300);
        lbBtn.setOnAction(e -> showLeaderboard());

        Button histBtn = styledButton("📜  My Match History", "#3a3734");
        histBtn.setMaxWidth(300);
        histBtn.setOnAction(e -> showHistory());

        Button logoutBtn = styledButton("← Logout", "#2b2825");
        logoutBtn.setMaxWidth(300);
        logoutBtn.setOnAction(e -> {
            GameSession.logout();
            showLogin();
        });

        root.getChildren().addAll(welcome, sub, pvpBtn, aiBtn, lbBtn, histBtn, logoutBtn);
        primaryStage.setScene(new Scene(root, 620, 720));
    }

    // 3. INTEGRATED CHESS BOARD SCREEN
    public static void showChessBoard() {
        IntegratedBoardView boardView = new IntegratedBoardView();
        primaryStage.setScene(new Scene(boardView.getRoot(), 640, 760));
    }

    // 4. DATABASE LEADERBOARD SCREEN (FR-25)
    public static void showLeaderboard() {
        VBox root = new VBox(16);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #1e1c1a;");

        Label title = new Label("🏆 Player Leaderboard (Live DB)");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #ebecd0;");

        List<GameSession.PlayerStanding> sorted = PlayerDAO.getLeaderboard();

        VBox listBox = new VBox(8);
        listBox.setMaxWidth(500);
        if (sorted.isEmpty()) {
            Label empty = new Label("No players recorded yet.");
            empty.setStyle("-fx-text-fill: #a8a29e;");
            listBox.getChildren().add(empty);
        } else {
            int rank = 1;
            for (GameSession.PlayerStanding p : sorted) {
                Label row = new Label(String.format("#%d  %-14s | W: %d  D: %d  L: %d  |  Points: %d",
                        rank++, p.username, p.wins, p.draws, p.losses, p.getPoints()));
                row.setStyle("-fx-background-color: #2b2825; -fx-text-fill: #ebecd0; -fx-padding: 10 14; -fx-background-radius: 6; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");
                row.setMaxWidth(Double.MAX_VALUE);
                listBox.getChildren().add(row);
            }
        }

        Button backBtn = styledButton("← Back to Menu", "#739552");
        backBtn.setOnAction(e -> showMainMenu());

        root.getChildren().addAll(title, listBox, backBtn);
        primaryStage.setScene(new Scene(root, 620, 720));
    }

    // 5. DATABASE MATCH HISTORY SCREEN (FR-23)
    public static void showHistory() {
        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #1e1c1a;");

        Label title = new Label("📜 Match History — " + GameSession.playerName);
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #ebecd0;");

        List<GameSession.GameRecord> records = GameDAO.getPlayerHistory(GameSession.currentPlayerId);

        VBox listBox = new VBox(10);
        listBox.setMaxWidth(520);
        if (records.isEmpty()) {
            Label empty = new Label("No completed matches saved yet. Play a match to record history!");
            empty.setStyle("-fx-text-fill: #a8a29e; -fx-font-size: 13px;");
            listBox.getChildren().add(empty);
        } else {
            for (GameSession.GameRecord rec : records) {
                VBox card = new VBox(4);
                card.setStyle("-fx-background-color: #2b2825; -fx-padding: 10 14; -fx-background-radius: 6;");
                Label top = new Label(rec.date + "  •  " + rec.mode + " vs " + rec.opponent + "  →  " + rec.result);
                top.setStyle("-fx-text-fill: #ebecd0; -fx-font-weight: bold; -fx-font-size: 12px;");
                Label moves = new Label("Moves: " + rec.moves);
                moves.setWrapText(true);
                moves.setStyle("-fx-text-fill: #a8a29e; -fx-font-size: 11px;");
                card.getChildren().addAll(top, moves);
                listBox.getChildren().add(card);
            }
        }

        ScrollPane scroll = new ScrollPane(listBox);
        scroll.setFitToWidth(true);
        scroll.setMaxWidth(540);
        scroll.setPrefHeight(480);
        scroll.setStyle("-fx-background: #1e1c1a; -fx-background-color: #1e1c1a;");

        Button backBtn = styledButton("← Back to Menu", "#739552");
        backBtn.setOnAction(e -> showMainMenu());

        root.getChildren().addAll(title, scroll, backBtn);
        primaryStage.setScene(new Scene(root, 620, 720));
    }

    public static Button styledButton(String text, String bgColor) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 11 20; -fx-background-radius: 6; -fx-cursor: hand;");
        return btn;
    }

    public static void main(String[] args) {
        launch(args);
    }
}