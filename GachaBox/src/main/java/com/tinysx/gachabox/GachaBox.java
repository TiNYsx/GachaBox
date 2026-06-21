package com.tinysx.gachabox;

import com.github.retrooper.packetevents.PacketEvents;
import com.tinysx.gachabox.command.GachaBoxCommand;
import com.tinysx.gachabox.config.ConfigLoader;
import com.tinysx.gachabox.cursor.ClickListener;
import com.tinysx.gachabox.cursor.CursorManager;
import com.tinysx.gachabox.cursor.RotationListener;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

public final class GachaBox extends JavaPlugin {

    private ConfigLoader configLoader;
    private CursorManager cursorManager;
    private RotationListener rotationListener;

    @SuppressWarnings("unused")
    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.configLoader = new ConfigLoader(this);

        this.cursorManager = new CursorManager(this, configLoader.getMenuConfig());
        this.rotationListener = new RotationListener(cursorManager);

        PacketEvents.getAPI().getEventManager().registerListener(rotationListener);

        getServer().getPluginManager().registerEvents(new ClickListener(cursorManager), this);

        GachaBoxCommand commandExecutor = new GachaBoxCommand(cursorManager);
        getCommand("gachabox").setExecutor(commandExecutor);
        getCommand("gb").setExecutor(commandExecutor);

        getLogger().info("\u001B[0m");
        getLogger().info("\u001B[36;1mGachaBox plugin \u001B[32;1menabled!\u001B[0m");
        getLogger().info("\u001B[37;1mMade with love, by \u001B[32;1mTiNYsx\u001B[0m");
        getLogger().info("\u001B[0m");

        int pluginId = 32123;
        Metrics metrics = new Metrics(this, pluginId);
    }

    @Override
    public void onDisable() {
        if (cursorManager != null) cursorManager.disableAll();
        if (rotationListener != null) {
            PacketEvents.getAPI().getEventManager().unregisterListener(rotationListener);
        }
        getLogger().info("\u001B[36;1mGachaBox plugin \u001B[31;1mdisabled!\u001B[0m");
    }

    public ConfigLoader getConfigLoader() {
        return configLoader;
    }

    public CursorManager getCursorManager() {
        return cursorManager;
    }
}
