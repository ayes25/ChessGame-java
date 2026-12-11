package gui;

public class GameSession {

    public static int currentPlayerId = -1;
    public static String username = "";
    public static String playerName = "Guest";
    public static String gameMode = "Human vs Human";

    public static void logout() {
        currentPlayerId = -1;
        username = "";
        playerName = "Guest";
    }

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
}