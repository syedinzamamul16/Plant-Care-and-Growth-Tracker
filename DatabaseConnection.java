package com.planttracker.database;

import java.sql.*;
import java.io.File;

public class DatabaseConnection {
    private static final String DB_NAME = "plant_tracker.db";
    private static Connection connection;
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:sqlite:" + getDatabasePath();
            connection = DriverManager.getConnection(url);
            createTables();
        }
        return connection;
    }
    
    private static String getDatabasePath() {
        String userHome = System.getProperty("user.home");
        String appDir = userHome + File.separator + ".planttracker";
        File dir = new File(appDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return appDir + File.separator + DB_NAME;
    }
    
    private static void createTables() throws SQLException {
        String createPlantsTable = """
            CREATE TABLE IF NOT EXISTS plants (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                water_frequency INTEGER NOT NULL,
                height REAL NOT NULL,
                last_watered_day INTEGER NOT NULL,
                health INTEGER NOT NULL,
                created_date TEXT NOT NULL,
                last_updated TEXT NOT NULL
            )
        """;
        
        String createDaysTable = """
            CREATE TABLE IF NOT EXISTS app_state (
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL
            )
        """;
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createPlantsTable);
            stmt.execute(createDaysTable);
        }
    }
    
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