package ru.flowcore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;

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
        if (plugin.getTeleportManager().isWarmingUp(player.getUniqueId())) {
            player.sendMessage("§cТелепортация уже выполняется.");
            return true;
        }

        Location spawn = player.getWorld().getSpawnLocation();
        player.sendMessage("§eТелепортация на спавн начнётся через 10 секунд. Не получайте урон.");
        plugin.getTeleportManager().startWarmup(player, spawn, 10, "Спавн", null);
        return true;
    }
}
