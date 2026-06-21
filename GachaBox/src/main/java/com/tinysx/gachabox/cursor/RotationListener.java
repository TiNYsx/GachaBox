package com.tinysx.gachabox.cursor;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientVehicleMove;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class RotationListener extends PacketListenerAbstract {

    private final CursorManager cursorManager;

    public RotationListener(CursorManager cursorManager) {
        super(PacketListenerPriority.LOW);
        this.cursorManager = cursorManager;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        UUID uuid = event.getUser().getUUID();
        if (uuid == null) return;
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return;
        if (!cursorManager.isActive(player)) return;

        if (event.getPacketType() == PacketType.Play.Client.VEHICLE_MOVE) {
            WrapperPlayClientVehicleMove vehicle = new WrapperPlayClientVehicleMove(event);
            cursorManager.handleRotation(player, vehicle.getYaw(), vehicle.getPitch());
            return;
        }

        if (!WrapperPlayClientPlayerFlying.isFlying(event.getPacketType())) return;
        if (event.getPacketType() == PacketType.Play.Client.PLAYER_FLYING) return;

        WrapperPlayClientPlayerFlying wrapper = new WrapperPlayClientPlayerFlying(event);

        float yaw = wrapper.getLocation().getYaw();
        float pitch = wrapper.getLocation().getPitch();
        cursorManager.handleRotation(player, yaw, pitch);
    }
}
