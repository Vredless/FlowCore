package ru.flowcore.commands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.flowcore.FlowCore;
import ru.flowcore.util.ActionBarUtil;

public class SpawnCommand implements CommandExecutor {

    private final FlowCore plugin;

    public SpawnCommand(FlowCore plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cТолько для игроков.");
            return true;
        }
        Player player = (Player) sender;

        if (!plugin.getAuthManager().isAuthenticated(player)) {
            player.sendMessage("§cСначала авторизуйтесь.");
            return true;
        }

        Location spawn = player.getWorld().getSpawnLocation();
        player.teleport(spawn);

        // Защита от урона на 10 секунд с отсчётом в action bar
        plugin.getCooldownManager().setCooldown("damage_protection", player.getUniqueId(), 10_000L);

        new BukkitRunnable() {
            int seconds = 10;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                if (seconds <= 0) {
                    ActionBarUtil.send(player, "§aЗащита от урона закончилась.");
                    cancel();
                    return;
                }
                ActionBarUtil.send(player, "§eЗащита от урона: §c" + seconds + " сек");
                seconds--;
            }
        }.runTaskTimer(plugin, 0L, 20L);

        player.sendMessage("§aВы телепортированы на спавн. Защита от урона: 10 сек.");
        return true;
    }
}
