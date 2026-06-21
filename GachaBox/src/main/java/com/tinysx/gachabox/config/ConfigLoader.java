package com.tinysx.gachabox.config;

import com.tinysx.gachabox.GachaBox;
import com.tinysx.gachabox.menu.ButtonType;
import com.tinysx.gachabox.menu.MenuButton;
import com.tinysx.gachabox.menu.MenuConfig;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class ConfigLoader {

    private final GachaBox plugin;
    private FileConfiguration config;

    private String prefix;
    private String language;
    private String guiTitle;
    private int guiRows;
    private MenuConfig menuConfig;

    public ConfigLoader(GachaBox plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        load();
    }

    public void load() {
        reload();
        this.prefix = config.getString("settings.prefix", "&8[&6GachaBox&8]");
        this.language = config.getString("settings.language", "en");
        this.guiTitle = config.getString("gui.title", "&8Gacha Box");
        this.guiRows = config.getInt("gui.rows", 3);
        this.menuConfig = loadMenuConfig();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public String getPrefix() {
        return prefix;
    }

    public String getLanguage() {
        return language;
    }

    public String getGuiTitle() {
        return guiTitle;
    }

    public int getGuiRows() {
        return guiRows;
    }

    public MenuConfig getMenuConfig() {
        return menuConfig;
    }

    public ConfigurationSection getRewardsSection() {
        return config.getConfigurationSection("rewards");
    }

    public List<String> getRewardCommands(String rewardKey) {
        return config.getStringList("rewards." + rewardKey + ".commands");
    }

    public double getRewardChance(String rewardKey) {
        return config.getDouble("rewards." + rewardKey + ".chance", 0.0);
    }

    public String getRewardDisplay(String rewardKey) {
        return config.getString("rewards." + rewardKey + ".display", rewardKey);
    }

    private MenuConfig loadMenuConfig() {
        ConfigurationSection section = config.getConfigurationSection("cursor-menu");
        if (section == null) return createDefaultMenuConfig();

        Location screenLoc = loadLocation(section.getConfigurationSection("screen-location"));
        double radius = section.getDouble("radius", 4.0);
        int face = section.getInt("face", -1);
        Material cursorItem = Material.matchMaterial(section.getString("cursor-item", "nether_star"));
        if (cursorItem == null) cursorItem = Material.NETHER_STAR;

        Vector cursorScale = new Vector(
            section.getDouble("cursor-scale.x", 0.4),
            section.getDouble("cursor-scale.y", 0.4),
            section.getDouble("cursor-scale.z", 0.4)
        );

        double lineSpacing = section.getDouble("line-spacing", 0.5);
        double topShifting = section.getDouble("top-shifting", 1.2);

        List<MenuButton> buttons = new ArrayList<>();
        ConfigurationSection buttonsSection = section.getConfigurationSection("buttons");
        if (buttonsSection != null) {
            for (String key : buttonsSection.getKeys(false)) {
                ConfigurationSection btnSec = buttonsSection.getConfigurationSection(key);
                if (btnSec == null) continue;
                try {
                    ButtonType type = ButtonType.valueOf(btnSec.getString("type", "PULL").toUpperCase());
                    int amount = btnSec.getInt("amount", 1);
                    int x = btnSec.getInt("x", 0);
                    int y = btnSec.getInt("y", 0);
                    int width = btnSec.getInt("width", 2);
                    int height = btnSec.getInt("height", 1);
                    String text = btnSec.getString("text", "");
                    String hoverText = btnSec.getString("hover-text", text);
                    buttons.add(new MenuButton(key, type, amount, x, y, width, height, text, hoverText));
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid button type in config: " + key);
                }
            }
        }

        return new MenuConfig(screenLoc, radius, face, cursorItem, cursorScale, lineSpacing, topShifting, buttons);
    }

    private Location loadLocation(ConfigurationSection section) {
        if (section == null) return new Location(null, 0.5, 100.5, 0.5);
        World world = plugin.getServer().getWorld(section.getString("world", "world"));
        double x = section.getDouble("x", 0.5);
        double y = section.getDouble("y", 100.5);
        double z = section.getDouble("z", 0.5);
        return new Location(world, x, y, z);
    }

    private MenuConfig createDefaultMenuConfig() {
        Location loc = new Location(null, 0.5, 100.5, 0.5);
        List<MenuButton> buttons = List.of(
            new MenuButton("pull-1", ButtonType.PULL, 1, 0, 0, 2, 1, "&a&lOpen x1", "&a&l▶ Open x1"),
            new MenuButton("pull-10", ButtonType.PULL, 10, 0, -1, 2, 1, "&e&lOpen x10", "&e&l▶ Open x10"),
            new MenuButton("back", ButtonType.BACK, 0, -3, -1, 1, 1, "&c&lBack", "&c&l◀ Back")
        );
        return new MenuConfig(loc, 4.0, -1, Material.NETHER_STAR, new Vector(0.4, 0.4, 0.4), 0.5, 1.2, buttons);
    }
}
