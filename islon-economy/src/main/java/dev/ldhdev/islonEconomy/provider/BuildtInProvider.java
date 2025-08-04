package dev.ldhdev.islonEconomy.provider;

import dev.ldhdev.islonApi.modules.economy.EconomyProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.UUID;

public class BuildtInProvider implements EconomyProvider {

    private final DataSource dataSource;

    public BuildtInProvider(DataSource dataSource) {
        this.dataSource = dataSource;
        this.createTables();
    }

    private void createTables() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS economy (
                    uuid VARCHAR(36) PRIMARY KEY,
                    balance DOUBLE NOT NULL DEFAULT 0
                )
            """);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public double getBalance(UUID uuid) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT balance FROM economy WHERE uuid = ?")) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    @Override
    public void setBalance(UUID uuid, double amount) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO economy (uuid, balance) VALUES (?, ?) ON DUPLICATE KEY UPDATE balance = ?"
             )) {
            stmt.setString(1, uuid.toString());
            stmt.setDouble(2, amount);
            stmt.setDouble(3, amount);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void add(UUID uuid, double amount) {
        setBalance(uuid, getBalance(uuid) + amount);
    }

    @Override
    public void remove(UUID uuid, double amount) {
        setBalance(uuid, getBalance(uuid) - amount);
    }
}
