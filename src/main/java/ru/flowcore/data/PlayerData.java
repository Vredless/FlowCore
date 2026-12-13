package ru.flowcore.data;

import org.bukkit.Location;

import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private String passwordHash;
    private boolean registered;
    private Location lastLocation; // последняя локация при выходе
    private Location home;         // точка дома

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.registered = false;
    }

    public UUID getUuid() { return uuid; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String hash) { this.passwordHash = hash; }
    public boolean isRegistered() { return registered; }
    public void setRegistered(boolean registered) { this.registered = registered; }
    public Location getLastLocation() { return lastLocation; }
    public void setLastLocation(Location loc) { this.lastLocation = loc; }
    public Location getHome() { return home; }
    public void setHome(Location home) { this.home = home; }
    public boolean hasHome() { return home != null; }
}
