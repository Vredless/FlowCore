package ru.flowcore.util;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import ru.flowcore.FlowCore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportManager {

    private final FlowCore plugin;
    private final Map<UUID, Warmup> warmups = new HashMap<>();

    public TeleportManager(FlowCore plugin) {
        this.plugin = plugin;
    }

    /**
     * Запускает вармап телепортации.
     * @param player    игрок
     * @param destination точка назначения
     * @param seconds   длительность вармапа
     * @param label     отображаемое имя (например, "Спавн", "Дом")
     * @param onComplete действие после успешного телепорта (можно null)
     */
    public void startWarmup(Player player, Location destination, int seconds,
                            String label, Runnable onComplete) {
        cancel(player);
        Warmup w = new Warmup(player, destination, seconds, label, onComplete);
        warmups.put(player.getUniqueId(), w);
        w.start();
    }

    public void cancel(Player player) {
        Warmup w = warmups.remove(player.getUniqueId());
        if (w != null) w.stop();
    }

    public boolean isWarmingUp(UUID uuid) {
        return warmups.containsKey(uuid);
    }

    private class Warmup {
        private final Player player;
        private final Location destination;
        private final String label;
        private final Runnable onComplete;
        private BukkitTask task;
        private int remaining;

        Warmup(Player player, Location destination, int seconds,
               String label, Runnable onComplete) {
            this.player = player;
            this.destination = destination;
            this.label = label;
            this.onComplete = onComplete;
            this.remaining = seconds;
        }

        void start() {
            task = plugin.getServer().getScheduler()
                    .runTaskTimer(plugin, this::tick, 0L, 20L);
        }

        private void tick() {
            if (!player.isOnline()) {
                stop();
                warmups.remove(player.getUniqueId());
                return;
            }
            if (remaining <= 0) {
                stop();
                warmups.remove(player.getUniqueId());
                player.teleport(destination);
                ActionBarUtil.send(player, "§a" + label + " — телепортация выполнена.");
                if (onComplete != null) onComplete.run();
                return;
            }
            ActionBarUtil.send(player,
                    "§e" + label + ": §c" + remaining + " сек §7(урон отменит телепорт)");
            remaining--;
        }

        void stop() {
            if (task != null) task.cancel();
        }
    }
}
