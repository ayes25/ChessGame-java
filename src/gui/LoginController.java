package gui;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginController {

    private static final Map<String, String> USERS = new HashMap<>();

    static {
        USERS.put("player1", "1234");
        USERS.put("player1@chess.com", "1234");
    }

    private boolean isSignUpMode = false;

    @FXML
    private VBox welcomeBox;

    @FXML
    private VBox emailFormBox;

    @FXML
    private Button topLoginBtn;

    @FXML
    private Label modeTitleLabel;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private VBox confirmPasswordBox;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button submitButton;

    @FXML
    private Label switchPromptLabel;

    @FXML
    private Hyperlink switchModeLink;

    @FXML
    private void showEmailForm() {
        clearStatus();
        welcomeBox.setVisible(false);
        welcomeBox.setManaged(false);
        emailFormBox.setVisible(true);
        emailFormBox.setManaged(true);
        topLoginBtn.setVisible(false);
    }

    @FXML
    private void showWelcomeScreen() {
        clearStatus();
        emailFormBox.setVisible(false);
        emailFormBox.setManaged(false);
        welcomeBox.setVisible(true);
        welcomeBox.setManaged(true);
        topLoginBtn.setVisible(true);
    }

    @FXML
    private void toggleMode() {
        isSignUpMode = !isSignUpMode;
        clearStatus();
        passwordField.clear();
        confirmPasswordField.clear();

        if (isSignUpMode) {
            modeTitleLabel.setText("Create Account");
            submitButton.setText("Sign Up");
            switchPromptLabel.setText("Already have an account?");
            switchModeLink.setText("Log In");
            confirmPasswordBox.setVisible(true);
            confirmPasswordBox.setManaged(true);
        } else {
            modeTitleLabel.setText("Log In with Email");
            submitButton.setText("Log In");
            switchPromptLabel.setText("New player?");
            switchModeLink.setText("Sign Up");
            confirmPasswordBox.setVisible(false);
            confirmPasswordBox.setManaged(false);
        }
    }

    @FXML
    
    private void handleSubmit() {
        System.out.println("LOGIN BUTTON CLICKED");
        clearStatus();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Email/Username aur password dono fill karna zaroori hain.");
            return;
        }

        if (username.length() < 3) {
            showError("Kam az kam 3 characters ka username/email likhein.");
            return;
        }

        if (isSignUpMode) {
            String confirmPassword = confirmPasswordField.getText();
            if (password.length() < 4) {
                showError("Password kam az kam 4 characters ka hona chahiye.");
                return;
            }
            if (!password.equals(confirmPassword)) {
                showError("Password aur Confirm Password match nahi kar rahe.");
                return;
            }
            String key = username.toLowerCase();
            if (USERS.containsKey(key)) {
                showError("Yeh account pehle se registered hai. Log In try karein.");
                return;
            }

            USERS.put(key, password);
            GameSession.playerName = username;
            showSuccess("Account ban gaya! Login ho rahe hain...");
            navigateToNextScreen();
        } else {
            String key = username.toLowerCase();
            String savedPassword = USERS.get(key);
            if (savedPassword == null || !savedPassword.equals(password)) {
                showError("Invalid email/username ya password.");
                return;
            }

            GameSession.playerName = username;
            showSuccess("Login successful! Welcome, " + username + ".");
            navigateToNextScreen();
        }
    }

    @FXML
    private void handleGoogleLogin() {
        GameSession.playerName = "Google Player";
        navigateToNextScreen();
    }

    @FXML
    private void handleGuestLogin() {
        GameSession.playerName = "Guest";
        navigateToNextScreen();
    }
private void navigateToNextScreen() {
    try {
        ChessBoardApp.setRoot("main_menu");
    } catch (IOException e) {
        showError("Main Menu load karne mein masla aaya: " + e.getMessage());
    }
}


    private void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #fca5a5; -fx-font-size: 12px;");
        statusLabel.setText(message);
    }

    private void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: #81b64c; -fx-font-size: 12px; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    private void clearStatus() {
        statusLabel.setText("");
    }
}
