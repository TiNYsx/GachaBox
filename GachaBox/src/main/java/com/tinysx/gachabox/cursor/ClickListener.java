package com.tinysx.gachabox.cursor;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDismountEvent;

public class ClickListener implements Listener {

    private final CursorManager cursorManager;

    public ClickListener(CursorManager cursorManager) {
        this.cursorManager = cursorManager;
    }

    @EventHandler
    public void onLeftClick(PlayerInteractEvent event) {
        if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            cursorManager.handleClick(event.getPlayer());
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!cursorManager.isActive(event.getPlayer())) return;
        Location to = event.getTo();
        Location lock = cursorManager.getLockLocation(event.getPlayer());
        if (lock == null) return;
        if (to.getX() != lock.getX() || to.getY() != lock.getY() || to.getZ() != lock.getZ()) {
            Location corrected = lock.clone();
            corrected.setYaw(to.getYaw());
            corrected.setPitch(to.getPitch());
            corrected.setWorld(to.getWorld());
            event.setTo(corrected);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cursorManager.closeMenu(event.getPlayer());
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (cursorManager.isActive(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDismount(EntityDismountEvent event) {
        if (event.getEntity() instanceof org.bukkit.entity.Player player) {
            if (cursorManager.isActive(player)) {
                event.setCancelled(true);
            }
        }
    }
}
