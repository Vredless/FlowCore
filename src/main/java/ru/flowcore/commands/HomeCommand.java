package ru.flowcore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;
import ru.flowcore.data.PlayerData;

public class HomeCommand implements CommandExecutor {

    private final FlowCore plugin;
    private static final long COOLDOWN_MS = 60 * 1000L;

    public HomeCommand(FlowCore plugin) { this.plugin = plugin; }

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

        PlayerData data = plugin.getAuthManager().getData(player);
        if (!data.hasHome()) {
            player.sendMessage("§cУ вас нет дома. Установите: /sethome");
            return true;
        }

        if (plugin.getTeleportManager().isWarmingUp(player.getUniqueId())) {
            player.sendMessage("§cТелепортация уже выполняется.");
            return true;
        }

        if (plugin.getCooldownManager().isOnCooldown("home", player.getUniqueId())) {
            long remaining = plugin.getCooldownManager()
                    .getRemaining("home", player.getUniqueId());
            player.sendMessage("§cПодождите: " + plugin.getCooldownManager().format(remaining));
            return true;
        }

        Location home = data.getHome();
        player.sendMessage("§eТелепортация домой через 10 секунд. Не получайте урон.");

        // Кулдаун начисляется только при успешном телепорте
        plugin.getTeleportManager().startWarmup(player, home, 10, "Дом", () ->
                plugin.getCooldownManager().setCooldown("home", player.getUniqueId(), COOLDOWN_MS)
        );
        return true;
    }
}
