package gui;
import javafx.scene.control.Alert;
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
    ChessBoardApp.setRoot("chessboard");
}

@FXML
private void handleStartPvC() throws IOException {
    GameSession.gameMode = "Human vs Computer";
    ChessBoardApp.setRoot("chessboard");
}

   @FXML
private void handleOpenHistory() throws IOException {
    ChessBoardApp.setRoot("history");
}

  @FXML
private void handleOpenLeaderboard() throws IOException {
    ChessBoardApp.setRoot("leaderboard");
}
@FXML
private void handleLogout() {

    GameSession.playerName = "Guest";

    try {
        ChessBoardApp.setRoot("login");
    } catch (IOException e) {
        e.printStackTrace();

        javafx.scene.control.Alert alert =
            new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR
            );

        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }
}
}
