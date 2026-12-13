package ru.flowcore.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import ru.flowcore.FlowCore;

public class ProtectionListener implements Listener {

    private final FlowCore plugin;

    public ProtectionListener(FlowCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        // Защита от урона (spawn/home)
        if (plugin.getCooldownManager().isOnCooldown("damage_protection", player.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        // Неавторизованные игроки неуязвимы
        if (!plugin.getAuthManager().isAuthenticated(player)) {
            event.setCancelled(true);
        }
    }
}
