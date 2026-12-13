package ru.flowcore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.flowcore.FlowCore;
import ru.flowcore.data.PlayerData;

public class SetHomeCommand implements CommandExecutor {

    private final FlowCore plugin;

    public SetHomeCommand(FlowCore plugin) { this.plugin = plugin; }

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
        data.setHome(player.getLocation());
        plugin.getAuthManager().saveData(data);
        player.sendMessage("§aТочка дома установлена.");
        return true;
    }
}
