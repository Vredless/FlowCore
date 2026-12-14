package ru.flowcore.auth;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.entity.EntityPickupItemEvent;
import ru.flowcore.FlowCore;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class AuthListener implements Listener {

    private final FlowCore plugin;
    private static final Set<String> ALLOWED = new HashSet<>(
            Arrays.asList("register", "login", "wakeup", "2fa"));

    public AuthListener(FlowCore plugin) { this.plugin = plugin; }

    private boolean isAuthed(Player p) {
        return plugin.getAuthManager().isAuthenticated(p);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onMove(PlayerMoveEvent e) {
        if (isAuthed(e.getPlayer())) return;
        if (e.getFrom().getBlockX() != e.getTo().getBlockX()
                || e.getFrom().getBlockZ() != e.getTo().getBlockZ()) {
            e.setTo(e.getFrom());
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent e) {
        if (!isAuthed(e.getPlayer())) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("§cСначала авторизуйтесь.");
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        if (isAuthed(e.getPlayer())) return;
        String cmd = e.getMessage().split(" ")[0].substring(1).toLowerCase();
        if (!ALLOWED.contains(cmd)) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("§cДоступны только /register, /login, /wakeup.");
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDrop(PlayerDropItemEvent e) {
        if (!isAuthed(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPickup(EntityPickupItemEvent e) {
        if (!(e.getEntity() instanceof Player)) return;
        if (!isAuthed((Player) e.getEntity())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent e) {
        if (!isAuthed(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventory(InventoryOpenEvent e) {
        if (e.getPlayer() instanceof Player && !isAuthed((Player) e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBreak(BlockBreakEvent e) {
        if (!isAuthed(e.getPlayer())) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlace(BlockPlaceEvent e) {
        if (!isAuthed(e.getPlayer())) e.setCancelled(true);
    }
}
