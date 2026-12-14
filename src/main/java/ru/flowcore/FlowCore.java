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
import ru.flowcore.telegram.TelegramBridge;
import ru.flowcore.util.CooldownManager;
import ru.flowcore.util.TeleportManager;

public class FlowCore extends JavaPlugin {

    private static FlowCore instance;

    private DatabaseManager databaseManager;
    private AuthManager authManager;
    private CooldownManager cooldownManager;
    private TeleportManager teleportManager;
    private TelegramBridge telegramBridge;
    private LoginCommand loginCommand;
    private World authWorld;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // 1. База данных (SQLite)
        databaseManager = new DatabaseManager(this);
        databaseManager.init();

        // 2. Менеджеры (порядок не критичен, кроме TelegramBridge после saveDefaultConfig)
        authManager = new AuthManager(this);
        cooldownManager = new CooldownManager();
        teleportManager = new TeleportManager(this);
        telegramBridge = new TelegramBridge(this);

        // 3. Мир для неавторизованных
        createAuthWorld();

        // 4. Слушатели событий
        Bukkit.getPluginManager().registerEvents(new AuthListener(this), this);
        Bukkit.getPluginManager().registerEvents(new JoinQuitListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ProtectionListener(this), this);

        // 5. Команды
        getCommand("register").setExecutor(new RegisterCommand(this));
        getCommand("wakeup").setExecutor(new WakeupCommand(this));
        getCommand("spawn").setExecutor(new SpawnCommand(this));
        getCommand("rtp").setExecutor(new RtpCommand(this));
        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("delhome").setExecutor(new DelHomeCommand(this));
        getCommand("2fa").setExecutor(new TwoFaCommand(this));

        // LoginCommand сохраняем в поле — он нужен JoinQuitListener для отмены polling
        loginCommand = new LoginCommand(this);
        getCommand("login").setExecutor(loginCommand);

        // 6. Лог статуса 2FA
        if (telegramBridge.isEnabled()) {
            getLogger().info("2FA (Telegram) включена: "
                    + getConfig().getString("telegram.service-url", "http://127.0.0.1:8080"));
        } else {
            getLogger().info("2FA (Telegram) отключена в config.yml");
        }

        getLogger().info("FlowCore включён. Мир авторизации: " + authWorld.getName());
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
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
        wc.generatorSettings("2;0;1;");
        wc.generateStructures(false);
        authWorld = wc.createWorld();
        authWorld.setSpawnLocation(0, 64, 0);
        authWorld.setStorm(false);
        authWorld.setThundering(false);
        authWorld.setDifficulty(org.bukkit.Difficulty.PEACEFUL);
        authWorld.setGameRuleValue("doMobSpawning", "false");
        authWorld.setGameRuleValue("doDaylightCycle", "false");
    }

    public static FlowCore getInstance() {
        return instance;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public AuthManager getAuthManager() {
        return authManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public TeleportManager getTeleportManager() {
        return teleportManager;
    }

    public TelegramBridge getTelegramBridge() {
        return telegramBridge;
    }

    public LoginCommand getLoginCommand() {
        return loginCommand;
    }

    public World getAuthWorld() {
        return authWorld;
    }
}
