package eshop;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * Singleton utility class for MySQL JDBC connectivity.
 * Mini Project – E-Shop | Java + MySQL
 */
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/eshop_db";
    private static final String USER     = "root";       // Change to your MySQL username
    private static final String PASSWORD = "";           // Change to your MySQL password

    private static Connection connection = null;

    /** Private constructor – use getConnection() */
    private DBConnection() {}

    /**
     * Returns a singleton Connection instance.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connected to eshop_db successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] MySQL Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
        }
        return connection;
    }

    /** Close the connection (call on application exit) */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
