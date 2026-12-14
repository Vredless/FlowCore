package ru.flowcore.listeners;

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

        plugin.getAuthManager().setAuthenticated(player, false);

        if (data.isRegistered()) {
            player.sendMessage("§eПожалуйста, войдите: §f/login <пароль>");
        } else {
            player.sendMessage("§eДобро пожаловать! Зарегистрируйтесь: §f/register <пароль> <пароль>");
        }

        // Телепорт в пустой мир авторизации
        Location authSpawn = plugin.getAuthWorld().getSpawnLocation();
        player.teleport(authSpawn);
        player.setInvulnerable(true);
        player.setAllowFlight(true);
        player.setFlying(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // 1. Отменяем активный вармап /spawn или /home
        plugin.getTeleportManager().cancel(player);

        // 2. Отменяем ожидание 2FA (polling к Python-сервису)
        if (plugin.getLoginCommand() != null) {
            plugin.getLoginCommand().cancelPolling(player.getUniqueId());
        }

        // 3. Сохраняем последнюю локацию, если игрок был авторизован и не в auth-мире
        PlayerData data = plugin.getAuthManager().getData(player);
        if (plugin.getAuthManager().isAuthenticated(player)
                && !player.getWorld().equals(plugin.getAuthWorld())) {
            data.setLastLocation(player.getLocation());
            plugin.getAuthManager().saveData(data);
        }

        // 4. Убираем флаг авторизации из памяти
        plugin.getAuthManager().remove(player);
    }
}
