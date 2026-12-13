package ru.flowcore.data;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.*;

public class DatabaseManager {

    private final JavaPlugin plugin;
    private Connection connection;

    public DatabaseManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void init() {
        try {
            Class.forName("org.sqlite.JDBC");
            File dbFile = new File(plugin.getDataFolder(), "flowcore.db");
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
            createTables();
        } catch (Exception e) {
            plugin.getLogger().severe("Не удалось подключиться к SQLite: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS players (" +
                "uuid TEXT PRIMARY KEY," +
                "password_hash TEXT," +
                "registered INTEGER DEFAULT 0," +
                "last_world TEXT," +
                "last_x REAL, last_y REAL, last_z REAL, last_yaw REAL, last_pitch REAL," +
                "home_world TEXT," +
                "home_x REAL, home_y REAL, home_z REAL, home_yaw REAL, home_pitch REAL" +
                ")"
            );
        }
    }

    public PlayerData loadPlayer(String uuid) {
        PlayerData data = new PlayerData(java.util.UUID.fromString(uuid));
        try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM players WHERE uuid = ?")) {
            ps.setString(1, uuid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                data.setPasswordHash(rs.getString("password_hash"));
                data.setRegistered(rs.getInt("registered") == 1);
                data.setLastLocation(readLocation(rs, "last"));
                data.setHome(readLocation(rs, "home"));
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка загрузки игрока " + uuid + ": " + e.getMessage());
        }
        return data;
    }

    public void savePlayer(PlayerData data) {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT OR REPLACE INTO players (uuid, password_hash, registered, " +
                "last_world, last_x, last_y, last_z, last_yaw, last_pitch, " +
                "home_world, home_x, home_y, home_z, home_yaw, home_pitch) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, data.getUuid().toString());
            ps.setString(2, data.getPasswordHash());
            ps.setInt(3, data.isRegistered() ? 1 : 0);
            writeLocation(ps, 4, data.getLastLocation());
            writeLocation(ps, 9, data.getHome());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Ошибка сохранения игрока " + data.getUuid() + ": " + e.getMessage());
        }
    }

    private Location readLocation(ResultSet rs, String prefix) throws SQLException {
        String worldName = rs.getString(prefix + "_world");
        if (worldName == null) return null;
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        double x = rs.getDouble(prefix + "_x");
        double y = rs.getDouble(prefix + "_y");
        double z = rs.getDouble(prefix + "_z");
        float yaw = rs.getFloat(prefix + "_yaw");
        float pitch = rs.getFloat(prefix + "_pitch");
        return new Location(world, x, y, z, yaw, pitch);
    }

    private void writeLocation(PreparedStatement ps, int startIndex, Location loc) throws SQLException {
        if (loc == null) {
            for (int i = 0; i < 5; i++) ps.setNull(startIndex + i, Types.NULL);
        } else {
            ps.setString(startIndex, loc.getWorld().getName());
            ps.setDouble(startIndex + 1, loc.getX());
            ps.setDouble(startIndex + 2, loc.getY());
            ps.setDouble(startIndex + 3, loc.getZ());
            ps.setFloat(startIndex + 4, loc.getYaw());
            ps.setFloat(startIndex + 5, loc.getPitch());
        }
    }

    public void close() {
        try { if (connection != null) connection.close(); } catch (SQLException ignored) {}
    }
}
