package com.chessgame;

import java.util.ArrayList;
import java.util.List;

public class GameSession {

    public static String playerName = "Guest";
    public static String gameMode = "Human vs Human";

    public static class GameRecord {
        public String date;
        public String mode;
        public String opponent;
        public String result;
        public String moves;

        public GameRecord(String date, String mode, String opponent, String result, String moves) {
            this.date = date;
            this.mode = mode;
            this.opponent = opponent;
            this.result = result;
            this.moves = moves;
        }
    }

    public static class PlayerStanding {
        public String username;
        public int wins;
        public int draws;
        public int losses;

        public PlayerStanding(String username, int wins, int draws, int losses) {
            this.username = username;
            this.wins = wins;
            this.draws = draws;
            this.losses = losses;
        }

        public int getPoints() {
            return (wins * 3) + (draws * 1);
        }
    }

    public static final List<GameRecord> GAME_HISTORY = new ArrayList<>();
    public static final List<PlayerStanding> LEADERBOARD_DATA = new ArrayList<>();

    static {
        LEADERBOARD_DATA.add(new PlayerStanding("Ayesha", 4, 1, 1));
        LEADERBOARD_DATA.add(new PlayerStanding("Javeria", 3, 2, 1));
        LEADERBOARD_DATA.add(new PlayerStanding("Minahil", 3, 0, 2));
        LEADERBOARD_DATA.add(new PlayerStanding("player1", 1, 1, 2));

        GAME_HISTORY.add(new GameRecord(
            "2026-11-24 14:30",
            "Human vs Computer",
            "Minimax Bot",
            "Win (Checkmate)",
            "1. e4 e5  2. Nf3 Nc6  3. Bc4 Bc5  4. Qxf7#"
        ));
        GAME_HISTORY.add(new GameRecord(
            "2026-11-23 18:10",
            "Human vs Human",
            "Player 2",
            "Draw (Stalemate)",
            "1. d4 d5  2. c4 e6  3. Nc3 Nf6"
        ));
    }
}