package com.tinysx.gachabox.cursor;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerCamera;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerRotation;
import org.bukkit.entity.Player;

public final class CameraLock {

    public static void setCamera(Player player, int entityId) {
        try {
            WrapperPlayServerCamera packet = new WrapperPlayServerCamera(entityId);
            PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
        } catch (Throwable ignored) {}
    }

    public static void setRotation(Player player, float yaw, float pitch) {
        try {
            WrapperPlayServerPlayerRotation packet = new WrapperPlayServerPlayerRotation(yaw, pitch);
            PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
        } catch (Throwable ignored) {}
    }

    private CameraLock() {}
}
