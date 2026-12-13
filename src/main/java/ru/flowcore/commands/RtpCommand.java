package ru.flowcore.commands;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;

import java.util.Random;

public class RtpCommand implements CommandExecutor {

    private final FlowCore plugin;
    private static final long COOLDOWN_MS = 10 * 60 * 1000L; // 10 минут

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

        World world = player.getWorld();
        Random random = new Random();
        int x = random.nextInt(5000) - 2500;
        int z = random.nextInt(5000) - 2500;
        int y = world.getHighestBlockYAt(x, z) + 1;
        Location target = new Location(world, x + 0.5, y, z + 0.5);

        player.teleport(target);
        plugin.getCooldownManager().setCooldown("rtp", player.getUniqueId(), COOLDOWN_MS);
        player.sendMessage("§aВы телепортированы в случайную точку. Кулдаун: 10 минут.");
        return true;
    }
}
