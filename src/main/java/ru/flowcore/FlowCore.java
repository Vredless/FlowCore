package ru.flowcore;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.plugin.java.JavaPlugin;
import ru.flowcore.auth.AuthListener;
import ru.flowcore.auth.AuthManager;
import ru.flowcore.commands.*;
import ru.flowcore.data.DatabaseManager;
import ru.flowcore.listeners.JoinQuitListener;
import ru.flowcore.listeners.ProtectionListener;
import ru.flowcore.util.CooldownManager;
import ru.flowcore.util.TeleportManager;

public class FlowCore extends JavaPlugin {

    private static FlowCore instance;

    private DatabaseManager databaseManager;
    private AuthManager authManager;
    private CooldownManager cooldownManager;
    private TeleportManager teleportManager;
    private World authWorld;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Инициализация БД
        databaseManager = new DatabaseManager(this);
        databaseManager.init();

        // Менеджеры
        authManager = new AuthManager(this);
        cooldownManager = new CooldownManager();
        teleportManager = new TeleportManager(this);

        // Создание пустого мира для неавторизованных
        createAuthWorld();

        // Регистрация событий
        Bukkit.getPluginManager().registerEvents(new AuthListener(this), this);
        Bukkit.getPluginManager().registerEvents(new JoinQuitListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ProtectionListener(this), this);

        // Регистрация команд
        getCommand("register").setExecutor(new RegisterCommand(this));
        getCommand("login").setExecutor(new LoginCommand(this));
        getCommand("wakeup").setExecutor(new WakeupCommand(this));
        getCommand("spawn").setExecutor(new SpawnCommand(this));
        getCommand("rtp").setExecutor(new RtpCommand(this));
        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("delhome").setExecutor(new DelHomeCommand(this));

        getLogger().info("FlowCore включён. Мир авторизации: " + authWorld.getName());
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) databaseManager.close();
        getLogger().info("FlowCore выключен.");
    }

    private void createAuthWorld() {
        String worldName = getConfig().getString("auth-world", "flowcore_auth");
        World existing = Bukkit.getWorld(worldName);
        if (existing != null) {
            authWorld = existing;
            return;
        }
        WorldCreator wc = new WorldCreator(worldName);
        wc.type(WorldType.FLAT);
        wc.generatorSettings("2;0;1;"); // пустой мир (void)
        wc.generateStructures(false);
        authWorld = wc.createWorld();
        authWorld.setSpawnLocation(0, 64, 0);
        authWorld.setStorm(false);
        authWorld.setThundering(false);
        authWorld.setDifficulty(org.bukkit.Difficulty.PEACEFUL);
        authWorld.setGameRuleValue("doMobSpawning", "false");
        authWorld.setGameRuleValue("doDaylightCycle", "false");
    }

    public static FlowCore getInstance() { return instance; }
    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public AuthManager getAuthManager() { return authManager; }
    public CooldownManager getCooldownManager() { return cooldownManager; }
    public TeleportManager getTeleportManager() { return teleportManager; }
    public World getAuthWorld() { return authWorld; }
}
