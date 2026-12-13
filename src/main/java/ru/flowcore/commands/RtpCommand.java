package ru.flowcore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;
import ru.flowcore.util.LocationUtil;

public class RtpCommand implements CommandExecutor {

    private final FlowCore plugin;
    private static final long COOLDOWN_MS = 10 * 60 * 1000L;

    public RtpCommand(FlowCore plugin) { this.plugin = plugin; }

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
        if (plugin.getCooldownManager().isOnCooldown("rtp", player.getUniqueId())) {
            long remaining = plugin.getCooldownManager().getRemaining("rtp", player.getUniqueId());
            player.sendMessage("§cПодождите: " + plugin.getCooldownManager().format(remaining));
            return true;
        }

        Location target = LocationUtil.randomLocation(player.getWorld(), 2500);
        player.teleport(target);
        plugin.getCooldownManager().setCooldown("rtp", player.getUniqueId(), COOLDOWN_MS);
        player.sendMessage("§aВы телепортированы в случайную точку. Кулдаун: 10 минут.");
        return true;
    }
}
