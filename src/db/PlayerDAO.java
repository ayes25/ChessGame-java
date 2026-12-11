package db;

import gui.GameSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO {

    public static String hashPassword(String plainPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hashing error", e);
        }
    }

    public static String registerPlayer(String username, String displayName, String password) {
        if (username == null || username.isBlank() || displayName == null || displayName.isBlank() || password == null || password.length() < 4) {
            return "All fields are required (password must be at least 4 characters).";
        }

        String insertPlayer = "INSERT INTO players (username, password_hash, display_name) VALUES (?, ?, ?)";
        String insertScore = "INSERT INTO player_scores (player_id, wins, draws, losses, points) VALUES (?, 0, 0, 0, 0)";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertPlayer, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username.trim());
                ps.setString(2, hashPassword(password));
                ps.setString(3, displayName.trim());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int playerId = rs.getInt(1);
                        try (PreparedStatement psScore = conn.prepareStatement(insertScore)) {
                            psScore.setInt(1, playerId);
                            psScore.executeUpdate();
                        }
                    }
                }
                conn.commit();
                return "SUCCESS";
            } catch (SQLException ex) {
                conn.rollback();
                if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("unique")) {
                    return "Username already exists. Please choose another.";
                }
                return "Database error during registration: " + ex.getMessage();
            }
        } catch (SQLException e) {
            return "Database connection failed: " + e.getMessage();
        }
    }

    public static boolean loginPlayer(String username, String password) {
        String sql = "SELECT player_id, username, display_name FROM players WHERE username = ? AND password_hash = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, hashPassword(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    GameSession.currentPlayerId = rs.getInt("player_id");
                    GameSession.playerName = rs.getString("display_name");
                    GameSession.username = rs.getString("username");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Login DB error: " + e.getMessage());
        }
        return false;
    }

    public static List<GameSession.PlayerStanding> getLeaderboard() {
        List<GameSession.PlayerStanding> list = new ArrayList<>();
        String sql = """
            SELECT p.display_name, s.wins, s.draws, s.losses
            FROM player_scores s
            JOIN players p ON p.player_id = s.player_id
            ORDER BY s.points DESC, s.wins DESC, p.display_name ASC
        """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new GameSession.PlayerStanding(
                        rs.getString("display_name"),
                        rs.getInt("wins"),
                        rs.getInt("draws"),
                        rs.getInt("losses")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Leaderboard fetch error: " + e.getMessage());
        }
        return list;
    }
}