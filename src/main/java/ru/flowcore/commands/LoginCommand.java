package ru.flowcore.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import ru.flowcore.FlowCore;
import ru.flowcore.telegram.TelegramBridge;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LoginCommand implements CommandExecutor {

    private final FlowCore plugin;
    private final Map<UUID, BukkitTask> pollingTasks = new ConcurrentHashMap<>();

    public LoginCommand(FlowCore plugin) {
        this.plugin = plugin;
    }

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

        if (pollingTasks.containsKey(player.getUniqueId())) {
            player.sendMessage("§eПодтверждение входа уже ожидается в Telegram.");
            return true;
        }

        if (!plugin.getAuthManager().verifyPassword(player, args[0])) {
            return true;
        }

        TelegramBridge bridge = plugin.getTelegramBridge();
        if (!bridge.isEnabled()) {
            plugin.getAuthManager().setAuthenticated(player, true);
            player.sendMessage("§aВход выполнен. Используйте /wakeup.");
            return true;
        }

        player.sendMessage("§eПроверка 2FA...");

        final UUID uuid = player.getUniqueId();
        final String name = player.getName();

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            TelegramBridge.ConfirmResult result = bridge.requestConfirmation(uuid, name);

            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;

                switch (result.state) {
                    case NOT_LINKED:
                        // 2FA не привязана — пускаем как обычно
                        plugin.getAuthManager().setAuthenticated(player, true);
                        player.sendMessage("§aВход выполнен. Используйте /wakeup.");
                        break;

                    case ERROR:
                        player.sendMessage("§cСервис 2FA недоступен. Вход отклонён.");
                        break;

                    case OK:
                        player.sendMessage("§eОжидайте подтверждения в Telegram (до 60 сек)...");
                        startPolling(player, result.requestId);
                        break;
                }
            });
        });

        return true;
    }

    private void startPolling(Player player, String requestId) {
        UUID uuid = player.getUniqueId();
        int timeoutSeconds = plugin.getConfig().getInt("telegram.timeout-seconds", 60);
        int maxAttempts = timeoutSeconds / 2;

        BukkitTask task = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin,
                new Runnable() {
                    int attempts = 0;

                    @Override
                    public void run() {
                        if (!player.isOnline()) {
                            stop();
                            return;
                        }
                        attempts++;
                        if (attempts > maxAttempts) {
                            stop();
                            Bukkit.getScheduler().runTask(plugin, () -> {
                                if (player.isOnline()) {
                                    player.kickPlayer("§cТаймаут подтверждения 2FA.");
                                }
                            });
                            return;
                        }

                        String status = plugin.getTelegramBridge().getStatus(requestId);

                        if ("approved".equals(status)) {
                            stop();
                            Bukkit.getScheduler().runTask(plugin, () -> {
                                if (player.isOnline()) {
                                    plugin.getAuthManager().setAuthenticated(player, true);
                                    player.sendMessage("§aВход подтверждён через Telegram! Используйте /wakeup.");
                                }
                            });
                        } else if ("denied".equals(status) || "timeout".equals(status)) {
                            stop();
                            Bukkit.getScheduler().runTask(plugin, () -> {
                                if (player.isOnline()) {
                                    player.kickPlayer("§cВход отклонён (2FA).");
                                }
                            });
                        }
                    }

                    private void stop() {
                        BukkitTask t = pollingTasks.remove(uuid);
                        if (t != null) t.cancel();
                    }
                }, 40L, 40L); // первая проверка через 2 сек, далее каждые 2 сек

        pollingTasks.put(uuid, task);
    }

    public void cancelPolling(UUID uuid) {
        BukkitTask t = pollingTasks.remove(uuid);
        if (t != null) t.cancel();
    }
}
