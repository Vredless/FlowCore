package ru.flowcore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;

public class RegisterCommand implements CommandExecutor {

    private final FlowCore plugin;

    public RegisterCommand(FlowCore plugin) { this.plugin = plugin; }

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

        if (args.length != 2) {
            player.sendMessage("§cИспользование: /register <пароль> <пароль>");
            return true;
        }

        if (plugin.getAuthManager().register(player, args[0], args[1])) {
            player.sendMessage("§aТеперь используйте /wakeup, чтобы появиться в мире.");
        }
        return true;
    }
}
