package com.hask.cash.storage;

import java.io.File;
import java.sql.*;
import java.util.*;

public class SQLiteStorage implements Storage {

    private final File dbFile;
    private Connection connection;

    public SQLiteStorage(File dbFile) {
        this.dbFile = dbFile;
    }

    @Override
    public void initialize() throws Exception {
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS hask_cash (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "cash REAL NOT NULL DEFAULT 0, " +
                "total_gasto REAL NOT NULL DEFAULT 0" +
                ")"
            );
        }
    }

    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {}
    }

    @Override
    public String getType() {
        return "SQLite";
    }

    private Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
        }
        return connection;
    }

    @Override
    public double getCash(UUID uuid) {
        String sql = "SELECT cash FROM hask_cash WHERE uuid = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("cash");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public void setCash(UUID uuid, double value) {
        String sql = "INSERT OR REPLACE INTO hask_cash (uuid, cash, total_gasto) VALUES (?, ?, " +
                     "COALESCE((SELECT total_gasto FROM hask_cash WHERE uuid = ?), 0))";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setDouble(2, value);
            ps.setString(3, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addCash(UUID uuid, double value) {
        String sql = "INSERT OR IGNORE INTO hask_cash (uuid, cash, total_gasto) VALUES (?, 0, 0)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        sql = "UPDATE hask_cash SET cash = cash + ? WHERE uuid = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setDouble(1, value);
            ps.setString(2, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean removeCash(UUID uuid, double value) {
        if (!hasCash(uuid, value)) return false;

        String sql = "UPDATE hask_cash SET cash = cash - ?, total_gasto = total_gasto + ? WHERE uuid = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setDouble(1, value);
            ps.setDouble(2, value);
            ps.setString(3, uuid.toString());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean hasCash(UUID uuid, double value) {
        return getCash(uuid) >= value;
    }

    @Override
    public List<Map.Entry<UUID, Double>> getTop(int limit) {
        List<Map.Entry<UUID, Double>> top = new ArrayList<>();
        String sql = "SELECT uuid, cash FROM hask_cash ORDER BY cash DESC LIMIT ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("uuid"));
                double cash = rs.getDouble("cash");
                top.add(new AbstractMap.SimpleEntry<>(uuid, cash));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return top;
    }
}
