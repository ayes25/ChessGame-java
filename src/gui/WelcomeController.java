package gui;

import java.io.IOException;
import javafx.fxml.FXML;

public class WelcomeController {

    @FXML
    private void handleOpenEmailLogin() {
        try {
            App.setRoot("login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleGoogleLogin() {
        GameSession.playerName = "Google Player";
        openMainMenu();
    }

    @FXML
    private void handleGuestLogin() {
        GameSession.playerName = "Guest";
        openMainMenu();
    }

    private void openMainMenu() {
        try {
            App.setRoot("main_menu");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
