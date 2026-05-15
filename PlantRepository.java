package com.planttracker.database;

import com.planttracker.models.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class PlantRepository {
    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void syncPlants(List<BasePlant> plants) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                StringBuilder idList = new StringBuilder();
                for (BasePlant p : plants) {
                    if (p.getId() > 0) {
                        if (idList.length() > 0) idList.append(",");
                        idList.append(p.getId());
                    }
                }

                String deleteSql = idList.length() > 0
                    ? "DELETE FROM plants WHERE id NOT IN (" + idList + ")"
                    : "DELETE FROM plants";
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate(deleteSql);
                }

                String upsertSql = """
                    INSERT INTO plants
                        (id, name, type, water_frequency, height,
                         last_watered_day, health, created_date, last_updated)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT(id) DO UPDATE SET
                        name             = excluded.name,
                        type             = excluded.type,
                        water_frequency  = excluded.water_frequency,
                        height           = excluded.height,
                        last_watered_day = excluded.last_watered_day,
                        health           = excluded.health,
                        created_date     = excluded.created_date,
                        last_updated     = excluded.last_updated
                """;

                try (PreparedStatement pstmt = conn.prepareStatement(upsertSql,
                        Statement.RETURN_GENERATED_KEYS)) {
                    for (BasePlant plant : plants) {
                        if (plant.getId() > 0) {
                            pstmt.setInt(1, plant.getId());
                        } else {
                            pstmt.setNull(1, Types.INTEGER);
                        }
                        pstmt.setString(2, plant.getName());
                        pstmt.setString(3, plant.getType());
                        pstmt.setInt(4, plant.getWaterFrequency());
                        pstmt.setDouble(5, plant.getHeight());
                        pstmt.setInt(6, plant.getLastWateredDay());
                        pstmt.setInt(7, plant.getHealth());
                        pstmt.setString(8, plant.getCreatedDate());
                        pstmt.setString(9, LocalDateTime.now().format(FORMATTER));
                        pstmt.executeUpdate();

                        if (plant.getId() <= 0) {
                            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                                if (keys.next()) {
                                    plant.setId(keys.getInt(1));
                                }
                            }
                        }
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void savePlant(BasePlant plant) throws SQLException {
        String sql = """
            INSERT INTO plants
                (id, name, type, water_frequency, height,
                 last_watered_day, health, created_date, last_updated)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name             = excluded.name,
                type             = excluded.type,
                water_frequency  = excluded.water_frequency,
                height           = excluded.height,
                last_watered_day = excluded.last_watered_day,
                health           = excluded.health,
                created_date     = excluded.created_date,
                last_updated     = excluded.last_updated
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            if (plant.getId() > 0) {
                pstmt.setInt(1, plant.getId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, plant.getName());
            pstmt.setString(3, plant.getType());
            pstmt.setInt(4, plant.getWaterFrequency());
            pstmt.setDouble(5, plant.getHeight());
            pstmt.setInt(6, plant.getLastWateredDay());
            pstmt.setInt(7, plant.getHealth());
            pstmt.setString(8, plant.getCreatedDate());
            pstmt.setString(9, LocalDateTime.now().format(FORMATTER));
            pstmt.executeUpdate();

            if (plant.getId() <= 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        plant.setId(keys.getInt(1));
                    }
                }
            }
        }
    }

    public static List<BasePlant> loadAllPlants() throws SQLException {
        List<BasePlant> plants = new ArrayList<>();
        String sql = "SELECT * FROM plants ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                BasePlant plant = createPlantFromResultSet(rs);
                if (plant != null) plants.add(plant);
            }
        }
        return plants;
    }

    public static void deletePlant(int id) throws SQLException {
        String sql = "DELETE FROM plants WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public static void saveCurrentDay(int day) throws SQLException {
        String sql = "INSERT INTO app_state (key, value) VALUES ('current_day', ?) " +
                     "ON CONFLICT(key) DO UPDATE SET value = excluded.value";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, String.valueOf(day));
            pstmt.executeUpdate();
        }
    }

    public static int loadCurrentDay() throws SQLException {
        String sql = "SELECT value FROM app_state WHERE key = 'current_day'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("value");
        }
        return 0;
    }

    private static BasePlant createPlantFromResultSet(ResultSet rs) throws SQLException {
        int id             = rs.getInt("id");
        String name        = rs.getString("name");
        String type        = rs.getString("type");
        int waterFrequency = rs.getInt("water_frequency");
        double height      = rs.getDouble("height");
        int lastWateredDay = rs.getInt("last_watered_day");
        int health         = rs.getInt("health");
        String createdDate = rs.getString("created_date");

        return switch (type) {
            case "INDOOR"    -> new IndoorPlant(id, name, waterFrequency, height,
                                                lastWateredDay, health, createdDate);
            case "OUTDOOR"   -> new OutdoorPlant(id, name, waterFrequency, height,
                                                 lastWateredDay, health, createdDate);
            case "MEDICINAL" -> new MedicinalPlant(id, name, waterFrequency, height,
                                                   lastWateredDay, health, createdDate);
            default          -> null;
        };
    }
}