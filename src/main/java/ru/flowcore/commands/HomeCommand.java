package ru.flowcore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.flowcore.FlowCore;
import ru.flowcore.data.PlayerData;
import ru.flowcore.util.ActionBarUtil;

public class HomeCommand implements CommandExecutor {

    private final FlowCore plugin;
    private static final long COOLDOWN_MS = 60 * 1000L; // 60 секунд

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

        if (plugin.getCooldownManager().isOnCooldown("home", player.getUniqueId())) {
            long remaining = plugin.getCooldownManager().getRemaining("home", player.getUniqueId());
            player.sendMessage("§cПодождите: " + plugin.getCooldownManager().format(remaining));
            return true;
        }

        Location home = data.getHome();
        player.teleport(home);
        plugin.getCooldownManager().setCooldown("home", player.getUniqueId(), COOLDOWN_MS);

        // Защита от урона на 10 секунд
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

        player.sendMessage("§aВы телепортированы домой. Защита от урона: 10 сек. Кулдаун: 60 сек.");
        return true;
    }
}
