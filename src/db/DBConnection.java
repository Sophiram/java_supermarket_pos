package db;

import java.sql.*;

public class DBConnection {
    private static final String URL      = "jdbc:mysql://localhost:3306/supermarket_pos?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = "";        // ← change to your MySQL password

    private static Connection conn = null;

    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (Exception e) {
            System.err.println("DB Connection Error: " + e.getMessage());
        }
        return conn;
    }

    public static void close() {
        try { if (conn != null) conn.close(); }
        catch (SQLException e) { e.printStackTrace(); }
    }
}