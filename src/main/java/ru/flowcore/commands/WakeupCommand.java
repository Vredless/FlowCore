package ru.flowcore.commands;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;
import ru.flowcore.data.PlayerData;

import java.util.Random;

public class WakeupCommand implements CommandExecutor {

    private final FlowCore plugin;

    public WakeupCommand(FlowCore plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cТолько для игроков.");
            return true;
        }
        Player player = (Player) sender;

        if (!plugin.getAuthManager().isAuthenticated(player)) {
            player.sendMessage("§cСначала войдите или зарегистрируйтесь.");
            return true;
        }

        PlayerData data = plugin.getAuthManager().getData(player);
        Location target = data.getLastLocation();

        if (target == null || target.getWorld() == null
                || target.getWorld().equals(plugin.getAuthWorld())) {
            // Случайная точка в обычном мире
            World world = plugin.getServer().getWorlds().get(0);
            Random random = new Random();
            int x = random.nextInt(2000) - 1000;
            int z = random.nextInt(2000) - 1000;
            int y = world.getHighestBlockYAt(x, z) + 1;
            target = new Location(world, x + 0.5, y, z + 0.5);
        }

        player.teleport(target);
        player.setInvulnerable(false);
        player.setAllowFlight(false);
        player.setFlying(false);
        player.sendMessage("§aВы появились в мире.");
        return true;
    }
}
