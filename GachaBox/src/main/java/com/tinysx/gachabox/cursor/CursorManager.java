package com.tinysx.gachabox.cursor;

import com.tinysx.gachabox.GachaBox;
import com.tinysx.gachabox.menu.MenuConfig;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CursorManager {

    private final GachaBox plugin;
    private final MenuConfig menuConfig;
    private final Map<UUID, CursorSession> sessions = new ConcurrentHashMap<>();

    public CursorManager(GachaBox plugin, MenuConfig menuConfig) {
        this.plugin = plugin;
        this.menuConfig = menuConfig;
    }

    public void openMenu(Player player) {
        closeMenu(player);
        CursorSession session = new CursorSession(plugin, player, menuConfig);
        session.activate();
        sessions.put(player.getUniqueId(), session);
    }

    public void closeMenu(Player player) {
        CursorSession session = sessions.remove(player.getUniqueId());
        if (session != null) session.deactivate();
    }

    public void handleRotation(Player player, float yaw, float pitch) {
        CursorSession session = sessions.get(player.getUniqueId());
        if (session != null) session.updateCursor(yaw, pitch);
    }

    public float getFixedYaw(Player player) {
        CursorSession session = sessions.get(player.getUniqueId());
        return session != null ? session.getFixedYaw() : 0f;
    }

    public float getFixedPitch(Player player) {
        CursorSession session = sessions.get(player.getUniqueId());
        return session != null ? session.getFixedPitch() : 0f;
    }

    public void handleClick(Player player) {
        CursorSession session = sessions.get(player.getUniqueId());
        if (session != null) session.handleClick();
    }

    public void toggleDebug(Player player) {
        CursorSession session = sessions.get(player.getUniqueId());
        if (session != null) session.toggleDebug();
    }

    public boolean isDebug(Player player) {
        CursorSession session = sessions.get(player.getUniqueId());
        return session != null && session.isDebug();
    }

    public boolean isActive(Player player) {
        return sessions.containsKey(player.getUniqueId());
    }

    public Location getLockLocation(Player player) {
        CursorSession session = sessions.get(player.getUniqueId());
        return session != null ? session.getLockLocation() : null;
    }

    public void disableAll() {
        sessions.values().forEach(CursorSession::deactivate);
        sessions.clear();
    }

    public MenuConfig getMenuConfig() {
        return menuConfig;
    }
}
