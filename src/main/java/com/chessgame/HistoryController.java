package com.chessgame;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;

public class HistoryController {

    @FXML private Label playerHeaderLabel;
    @FXML private ListView<String> gamesListView;
    @FXML private TextArea movesTextArea;

    @FXML
    public void initialize() {
        playerHeaderLabel.setText("Match History — " + GameSession.playerName);

        if (GameSession.GAME_HISTORY.isEmpty()) {
            gamesListView.getItems().add("No completed games found yet.");
            return;
        }

        for (GameSession.GameRecord record : GameSession.GAME_HISTORY) {
            String summary = record.date + "  |  " + record.mode + " vs " + record.opponent + "  →  " + record.result;
            gamesListView.getItems().add(summary);
        }

        gamesListView.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            int index = newVal.intValue();
            if (index >= 0 && index < GameSession.GAME_HISTORY.size()) {
                GameSession.GameRecord selected = GameSession.GAME_HISTORY.get(index);
                movesTextArea.setText(
                    "Date: " + selected.date + "\n" +
                    "Mode: " + selected.mode + "\n" +
                    "Opponent: " + selected.opponent + "\n" +
                    "Result: " + selected.result + "\n\n" +
                    "Moves:\n" + selected.moves
                );
            }
        });
    }

    @FXML
    private void handleBack() throws IOException {
        App.setRoot("main_menu");
    }
}