package com.chessgame;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class LeaderboardController {

    public static class RowItem {
        int rank;
        String player;
        int wins;
        int draws;
        int losses;
        int points;

        public RowItem(int rank, String player, int wins, int draws, int losses, int points) {
            this.rank = rank;
            this.player = player;
            this.wins = wins;
            this.draws = draws;
            this.losses = losses;
            this.points = points;
        }
    }

    @FXML private TableView<RowItem> leaderboardTable;
    @FXML private TableColumn<RowItem, Number> rankCol;
    @FXML private TableColumn<RowItem, String> playerCol;
    @FXML private TableColumn<RowItem, Number> winsCol;
    @FXML private TableColumn<RowItem, Number> drawsCol;
    @FXML private TableColumn<RowItem, Number> lossesCol;
    @FXML private TableColumn<RowItem, Number> pointsCol;

    @FXML
    public void initialize() {
        rankCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().rank));
        playerCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().player));
        winsCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().wins));
        drawsCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().draws));
        lossesCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().losses));
        pointsCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().points));

        List<GameSession.PlayerStanding> sorted = new ArrayList<>(GameSession.LEADERBOARD_DATA);
        sorted.sort(Comparator.comparingInt(GameSession.PlayerStanding::getPoints).reversed());

        List<RowItem> rows = new ArrayList<>();
        int rank = 1;
        for (GameSession.PlayerStanding p : sorted) {
            rows.add(new RowItem(rank++, p.username, p.wins, p.draws, p.losses, p.getPoints()));
        }

        leaderboardTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void handleBack() throws IOException {
        App.setRoot("main_menu");
    }
}