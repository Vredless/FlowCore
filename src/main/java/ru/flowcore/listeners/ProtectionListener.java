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

    /** Отмена вармапа телепортации при получении урона. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamageCancelWarmup(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        if (plugin.getTeleportManager().isWarmingUp(player.getUniqueId())) {
            plugin.getTeleportManager().cancel(player);
            player.sendMessage("§cТелепортация отменена — вы получили урон.");
        }
    }

    /** Неавторизованные игроки неуязвимы. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAuthWorldDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        if (!plugin.getAuthManager().isAuthenticated(player)) {
            event.setCancelled(true);
        }
    }
}
