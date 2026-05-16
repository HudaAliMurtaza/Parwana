package com.parwana.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * [GoF — Singleton]
 * Manages a single shared JDBC connection to the MySQL database.
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://127.0.0.1:3307/parwana_db";
    private static final String USER = "root";
    private static final String PASS = ""; // Leave empty as per your config

    private static Connection connection;

    private DatabaseConnection() {}

    /**
     * Returns a shared connection. Reconnects if closed.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASS);
        }
        return connection;
    }

    /**
     * Closes the shared connection if open.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
