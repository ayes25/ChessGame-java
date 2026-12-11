package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:chessgame.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
            initializeTables();
        } catch (Exception e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeTables() throws SQLException {
        String playersSql = """
            CREATE TABLE IF NOT EXISTS players (
                player_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                display_name TEXT NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            );
        """;

        String scoresSql = """
            CREATE TABLE IF NOT EXISTS player_scores (
                player_id INTEGER PRIMARY KEY,
                wins INTEGER DEFAULT 0,
                draws INTEGER DEFAULT 0,
                losses INTEGER DEFAULT 0,
                points INTEGER DEFAULT 0,
                FOREIGN KEY (player_id) REFERENCES players(player_id)
            );
        """;

        String gamesSql = """
            CREATE TABLE IF NOT EXISTS games (
                game_id INTEGER PRIMARY KEY AUTOINCREMENT,
                mode TEXT NOT NULL,
                player_white_id INTEGER NOT NULL,
                player_black_label TEXT NOT NULL,
                result TEXT NOT NULL,
                completed_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (player_white_id) REFERENCES players(player_id)
            );
        """;

        String movesSql = """
            CREATE TABLE IF NOT EXISTS game_moves (
                move_id INTEGER PRIMARY KEY AUTOINCREMENT,
                game_id INTEGER NOT NULL,
                move_number INTEGER NOT NULL,
                move_notation TEXT NOT NULL,
                FOREIGN KEY (game_id) REFERENCES games(game_id)
            );
        """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(playersSql);
            stmt.execute(scoresSql);
            stmt.execute(gamesSql);
            stmt.execute(movesSql);
        }
    }
}