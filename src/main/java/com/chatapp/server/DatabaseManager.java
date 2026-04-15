package com.chatapp.server;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:chatapp.db";

    public static void initialize() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                // Create Users Table
                String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                        + "user_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                        + "username VARCHAR(50) UNIQUE NOT NULL,"
                        + "password_hash VARCHAR(255) NOT NULL"
                        + ");";
                
                // Create Messages Table
                String createMessagesTable = "CREATE TABLE IF NOT EXISTS messages ("
                        + "message_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                        + "sender_username VARCHAR(50) NOT NULL,"
                        + "content TEXT NOT NULL,"
                        + "sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ");";

                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(createUsersTable);
                    stmt.execute(createMessagesTable);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static boolean registerUser(String username, String password) {
        String insertSQL = "INSERT INTO users(username, password_hash) VALUES(?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password); // Currently stored as plain text for simplicity, in production HASH IT!
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean authenticateUser(String username, String password) {
        String querySQL = "SELECT password_hash FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(querySQL)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password_hash").equals(password);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void saveMessage(String senderUsername, String message) {
        String insertSQL = "INSERT INTO messages(sender_username, content) VALUES(?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            pstmt.setString(1, senderUsername);
            pstmt.setString(2, message);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
