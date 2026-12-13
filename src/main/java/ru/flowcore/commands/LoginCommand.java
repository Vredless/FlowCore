package ru.flowcore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;

public class LoginCommand implements CommandExecutor {

    private final FlowCore plugin;

    public LoginCommand(FlowCore plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cТолько для игроков.");
            return true;
        }
        Player player = (Player) sender;

        if (plugin.getAuthManager().isAuthenticated(player)) {
            player.sendMessage("§cВы уже авторизованы.");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage("§cИспользование: /login <пароль>");
            return true;
        }

        if (plugin.getAuthManager().login(player, args[0])) {
            player.sendMessage("§aТеперь используйте /wakeup, чтобы появиться в мире.");
        }
        return true;
    }
}
