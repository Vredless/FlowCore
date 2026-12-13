package ru.flowcore.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.flowcore.FlowCore;
import ru.flowcore.data.PlayerData;

public class JoinQuitListener implements Listener {

    private final FlowCore plugin;

    public JoinQuitListener(FlowCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerData data = plugin.getAuthManager().getData(player);

        if (data.isRegistered()) {
            plugin.getAuthManager().setAuthenticated(player, false);
            player.sendMessage("§eПожалуйста, войдите: §f/login <пароль>");
        } else {
            plugin.getAuthManager().setAuthenticated(player, false);
            player.sendMessage("§eДобро пожаловать! Зарегистрируйтесь: §f/register <пароль> <пароль>");
        }

        // Телепорт в мир авторизации
        Location authSpawn = plugin.getAuthWorld().getSpawnLocation();
        player.teleport(authSpawn);
        player.setInvulnerable(true);
        player.setAllowFlight(true);
        player.setFlying(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // Отмена активного вармапа
        plugin.getTeleportManager().cancel(player);

        PlayerData data = plugin.getAuthManager().getData(player);
        if (plugin.getAuthManager().isAuthenticated(player)
                && !player.getWorld().equals(plugin.getAuthWorld())) {
            data.setLastLocation(player.getLocation());
            plugin.getAuthManager().saveData(data);
        }
        plugin.getAuthManager().remove(player);
    }
}
