package ru.flowcore.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Random;

public final class LocationUtil {

    private static final Random RANDOM = new Random();

    private LocationUtil() {}

    public static String serialize(Location loc) {
        if (loc == null || loc.getWorld() == null) return null;
        return String.format("%s;%f;%f;%f;%f;%f",
                loc.getWorld().getName(),
                loc.getX(), loc.getY(), loc.getZ(),
                loc.getYaw(), loc.getPitch());
    }

    public static Location deserialize(String s) {
        if (s == null || s.isEmpty()) return null;
        String[] p = s.split(";");
        if (p.length < 6) return null;
        World w = Bukkit.getWorld(p[0]);
        if (w == null) return null;
        try {
            return new Location(w,
                    Double.parseDouble(p[1]),
                    Double.parseDouble(p[2]),
                    Double.parseDouble(p[3]),
                    Float.parseFloat(p[4]),
                    Float.parseFloat(p[5]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Случайная точка на поверхности в радиусе range от центра мира. */
    public static Location randomLocation(World world, int range) {
        int x = RANDOM.nextInt(range * 2) - range;
        int z = RANDOM.nextInt(range * 2) - range;
        int y = world.getHighestBlockYAt(x, z) + 1;
        return new Location(world, x + 0.5, y, z + 0.5);
    }
}
