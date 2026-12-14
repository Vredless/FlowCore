package ru.flowcore.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;

public class TwoFaCommand implements CommandExecutor {

    private final FlowCore plugin;

    public TwoFaCommand(FlowCore plugin) {
        this.plugin = plugin;
    }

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

        if (!plugin.getTelegramBridge().isEnabled()) {
            player.sendMessage("§c2FA отключена на сервере.");
            return true;
        }

        if (args.length != 1 || !args[0].equalsIgnoreCase("link")) {
            player.sendMessage("§eИспользование: §f/2fa link");
            return true;
        }

        player.sendMessage("§eГенерация кода...");

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            String code = plugin.getTelegramBridge()
                    .generateLinkCode(player.getUniqueId(), player.getName());

            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;
                if (code == null) {
                    player.sendMessage("§cНе удалось получить код. Сервис 2FA недоступен.");
                    return;
                }
                player.sendMessage("§aОтправьте боту в Telegram команду: §f/link " + code);
                player.sendMessage("§7Код действует 5 минут.");
            });
        });

        return true;
    }
}
