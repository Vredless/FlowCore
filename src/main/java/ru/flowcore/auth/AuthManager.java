package ru.flowcore.auth;

import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;
import ru.flowcore.data.PlayerData;

import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AuthManager {

    private final FlowCore plugin;
    private final Map<UUID, Boolean> authenticated = new HashMap<>();

    public AuthManager(FlowCore plugin) {
        this.plugin = plugin;
    }

    public boolean isAuthenticated(Player player) {
        return authenticated.getOrDefault(player.getUniqueId(), false);
    }

    public void setAuthenticated(Player player, boolean value) {
        authenticated.put(player.getUniqueId(), value);
    }

    public void remove(Player player) {
        authenticated.remove(player.getUniqueId());
    }

    public PlayerData getData(Player player) {
        return plugin.getDatabaseManager().loadPlayer(player.getUniqueId().toString());
    }

    public void saveData(PlayerData data) {
        plugin.getDatabaseManager().savePlayer(data);
    }

    public boolean register(Player player, String pass1, String pass2) {
        if (!pass1.equals(pass2)) {
            player.sendMessage("§cПароли не совпадают!");
            return false;
        }
        if (pass1.length() < 4) {
            player.sendMessage("§cПароль должен содержать минимум 4 символа.");
            return false;
        }
        PlayerData data = getData(player);
        if (data.isRegistered()) {
            player.sendMessage("§cВы уже зарегистрированы. Используйте /login <пароль>.");
            return false;
        }
        data.setPasswordHash(hash(pass1));
        data.setRegistered(true);
        saveData(data);
        setAuthenticated(player, true);
        player.sendMessage("§aРегистрация успешна! Добро пожаловать.");
        return true;
    }

    public boolean login(Player player, String password) {
        PlayerData data = getData(player);
        if (!data.isRegistered()) {
            player.sendMessage("§cСначала зарегистрируйтесь: /register <пароль> <пароль>");
            return false;
        }
        if (!data.getPasswordHash().equals(hash(password))) {
            player.sendMessage("§cНеверный пароль.");
            return false;
        }
        setAuthenticated(player, true);
        player.sendMessage("§aВход выполнен успешно!");
        return true;
    }

    private String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean verifyPassword(Player player, String password) {
        PlayerData data = getData(player);
        if (!data.isRegistered()) {
            player.sendMessage("§cСначала зарегистрируйтесь: /register <пароль> <пароль>");
            return false;
        }
        if (!data.getPasswordHash().equals(hash(password))) {
            player.sendMessage("§cНеверный пароль.");
            return false;
        }
        return true;
    }
}
