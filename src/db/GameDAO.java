package db;

import gui.GameSession;
import model.Move;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameDAO {

    public static boolean saveCompletedGame(int playerId, String mode, String opponentLabel,
                                            String resultText, int pointsEarned, List<Move> moves) {
        if (playerId <= 0) return false;

        String insertGame = "INSERT INTO games (mode, player_white_id, player_black_label, result) VALUES (?, ?, ?, ?)";
        String insertMove = "INSERT INTO game_moves (game_id, move_number, move_notation) VALUES (?, ?, ?)";
        String updateScore = """
            UPDATE player_scores
            SET wins = wins + ?,
                draws = draws + ?,
                losses = losses + ?,
                points = points + ?
            WHERE player_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int gameId = -1;
                try (PreparedStatement psGame = conn.prepareStatement(insertGame, Statement.RETURN_GENERATED_KEYS)) {
                    psGame.setString(1, mode);
                    psGame.setInt(2, playerId);
                    psGame.setString(3, opponentLabel);
                    psGame.setString(4, resultText);
                    psGame.executeUpdate();
                    try (ResultSet rs = psGame.getGeneratedKeys()) {
                        if (rs.next()) gameId = rs.getInt(1);
                    }
                }

                if (gameId != -1 && moves != null) {
                    try (PreparedStatement psMove = conn.prepareStatement(insertMove)) {
                        int moveNum = 1;
                        for (Move m : moves) {
                            psMove.setInt(1, gameId);
                            psMove.setInt(2, moveNum++);
                            psMove.setString(3, m.toString());
                            psMove.addBatch();
                        }
                        psMove.executeBatch();
                    }
                }

                int w = (pointsEarned == 3) ? 1 : 0;
                int d = (pointsEarned == 1) ? 1 : 0;
                int l = (pointsEarned == 0) ? 1 : 0;

                try (PreparedStatement psScore = conn.prepareStatement(updateScore)) {
                    psScore.setInt(1, w);
                    psScore.setInt(2, d);
                    psScore.setInt(3, l);
                    psScore.setInt(4, pointsEarned);
                    psScore.setInt(5, playerId);
                    psScore.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                System.err.println("Failed to save game transaction: " + ex.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.err.println("DB connection error during game save: " + e.getMessage());
            return false;
        }
    }

    public static List<GameSession.GameRecord> getPlayerHistory(int playerId) {
        List<GameSession.GameRecord> history = new ArrayList<>();
        if (playerId <= 0) return history;

        String gameSql = """
            SELECT game_id, completed_at, mode, player_black_label, result
            FROM games
            WHERE player_white_id = ?
            ORDER BY game_id DESC
        """;
        String movesSql = "SELECT move_number, move_notation FROM game_moves WHERE game_id = ? ORDER BY move_number ASC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement psGame = conn.prepareStatement(gameSql)) {
            psGame.setInt(1, playerId);
            try (ResultSet rs = psGame.executeQuery()) {
                while (rs.next()) {
                    int gameId = rs.getInt("game_id");
                    List<String> moveList = new ArrayList<>();
                    try (PreparedStatement psMoves = conn.prepareStatement(movesSql)) {
                        psMoves.setInt(1, gameId);
                        try (ResultSet rsMoves = psMoves.executeQuery()) {
                            while (rsMoves.next()) {
                                moveList.add(rsMoves.getInt("move_number") + ". " + rsMoves.getString("move_notation"));
                            }
                        }
                    }
                    String movesJoined = moveList.isEmpty() ? "No moves" : String.join("  ", moveList);
                    history.add(new GameSession.GameRecord(
                            rs.getString("completed_at"),
                            rs.getString("mode"),
                            rs.getString("player_black_label"),
                            rs.getString("result"),
                            movesJoined
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("History fetch error: " + e.getMessage());
        }
        return history;
    }
}