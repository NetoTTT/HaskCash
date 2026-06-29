package com.hask.cash.storage;

import java.sql.*;
import java.util.*;

public class MySQLStorage implements Storage {

    private final String host;
    private final int port;
    private final String database;
    private final String user;
    private final String password;
    private Connection connection;

    public MySQLStorage(String host, int port, String database, String user, String password) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
    }

    @Override
    public void initialize() throws Exception {
        Class.forName("com.mysql.jdbc.Driver");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false";
        connection = DriverManager.getConnection(url, user, password);

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS hask_cash (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "cash DOUBLE NOT NULL DEFAULT 0, " +
                "total_gasto DOUBLE NOT NULL DEFAULT 0" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8"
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
        return "MySQL";
    }

    private Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false";
            connection = DriverManager.getConnection(url, user, password);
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
        String sql = "INSERT INTO hask_cash (uuid, cash, total_gasto) VALUES (?, ?, 0) " +
                     "ON DUPLICATE KEY UPDATE cash = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setDouble(2, value);
            ps.setDouble(3, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addCash(UUID uuid, double value) {
        String sql = "INSERT INTO hask_cash (uuid, cash, total_gasto) VALUES (?, ?, 0) " +
                     "ON DUPLICATE KEY UPDATE cash = cash + ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setDouble(2, value);
            ps.setDouble(3, value);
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
