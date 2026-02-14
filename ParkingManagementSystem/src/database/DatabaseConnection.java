package database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection Singleton - Updated for SQLite
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    
    // SQLite uses a file path. This creates a file named parking_management.db in your database folder.
    // Change your URL line to this:
    private static final String DB_NAME = "parking_management.db";
    private static final String URL = "jdbc:sqlite:" + System.getProperty("user.dir") + File.separator + DB_NAME;
    
    private DatabaseConnection() {
        try {
            // Load the SQLite JDBC Driver
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(URL);
            System.out.println("SQLite Database connected successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found! Ensure the JAR is in the /lib folder.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Connection to SQLite database failed!");
            e.printStackTrace();
        }
    }
    
    public static DatabaseConnection getInstance() {
        if (instance == null || !isConnectionValid()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    private static boolean isConnectionValid() {
        try {
            return instance != null && 
                   instance.connection != null && 
                   !instance.connection.isClosed();
            // Note: SQLite might not support .isValid(2) depending on driver version
        } catch (SQLException e) {
            return false;
        }
    }
    
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("SQLite connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}