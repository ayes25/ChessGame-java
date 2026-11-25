package com.chessgame;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainMenuController {

    @FXML
    private Label welcomeLabel;

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + GameSession.playerName + "!");
    }

    @FXML
    private void handleStartPvP() throws IOException {
        GameSession.gameMode = "Human vs Human";
        App.setRoot("chessboard");
    }

    @FXML
    private void handleStartPvC() throws IOException {
        GameSession.gameMode = "Human vs Computer";
        App.setRoot("chessboard");
    }

    @FXML
    private void handleOpenHistory() throws IOException {
        App.setRoot("history");
    }

    @FXML
    private void handleOpenLeaderboard() throws IOException {
        App.setRoot("leaderboard");
    }

    @FXML
    private void handleLogout() throws IOException {
        GameSession.playerName = "Guest";
        App.setRoot("login");
    }
}