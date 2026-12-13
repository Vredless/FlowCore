package ru.flowcore.util;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final Map<String, Map<UUID, Long>> cooldowns = new HashMap<>();

    public void setCooldown(String key, UUID uuid, long millis) {
        cooldowns.computeIfAbsent(key, k -> new HashMap<>())
                 .put(uuid, System.currentTimeMillis() + millis);
    }

    public long getRemaining(String key, UUID uuid) {
        Map<UUID, Long> map = cooldowns.get(key);
        if (map == null) return 0L;
        Long expire = map.get(uuid);
        if (expire == null) return 0L;
        long remaining = expire - System.currentTimeMillis();
        if (remaining <= 0) {
            map.remove(uuid);
            return 0L;
        }
        return remaining;
    }

    public boolean isOnCooldown(String key, UUID uuid) {
        return getRemaining(key, uuid) > 0;
    }

    public String format(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        seconds %= 60;
        if (minutes > 0) return minutes + " мин " + seconds + " сек";
        return seconds + " сек";
    }
}
