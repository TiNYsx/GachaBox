package com.tinysx.gachabox.cursor;

import com.tinysx.gachabox.GachaBox;
import com.tinysx.gachabox.menu.MenuButton;
import com.tinysx.gachabox.menu.MenuConfig;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.*;

public class CursorSession {

    private static final float SENSITIVITY = 0.044f;

    private final GachaBox plugin;
    private final Player player;
    private final MenuConfig config;

    private Location originalLocation;
    private GameMode originalGameMode;
    private volatile boolean active;
    private ItemDisplay cursorDisplay;
    private final Map<String, TextDisplay> textDisplays = new LinkedHashMap<>();
    private final Map<String, Set<GridCell>> buttonCells = new LinkedHashMap<>();
    private String hoveredButtonId;
    private final float fixedYaw;
    private final float fixedPitch;
    private float cursorOffsetX;
    private float cursorOffsetY;
    private boolean debug;
    private ArmorStand cameraStand;
    private BukkitTask tickTask;

    private record GridCell(int x, int y, int z) {}

    public CursorSession(GachaBox plugin, Player player, MenuConfig config) {
        this.plugin = plugin;
        this.player = player;
        this.config = config;
        this.fixedYaw = (config.face() == -1) ? -180f : 0f;
        this.fixedPitch = 0f;
    }

    public void activate() {
        Location screenLoc = config.screenLocation();

        originalLocation = player.getLocation();
        originalGameMode = player.getGameMode();

        cursorOffsetX = 0f;
        cursorOffsetY = 0f;

        Location standLoc = screenLoc.clone();
        standLoc.setYaw(fixedYaw);
        standLoc.setPitch(fixedPitch);
        cameraStand = screenLoc.getWorld().spawn(standLoc, ArmorStand.class, a -> {
            a.setInvisible(true);
            a.setGravity(false);
            a.setPersistent(false);
            a.setCollidable(false);
            a.setMarker(true);
        });

        player.setGameMode(GameMode.SPECTATOR);
        cameraStand.addPassenger(player);
        CameraLock.setCamera(player, cameraStand.getEntityId());
        CameraLock.setRotation(player, fixedYaw, fixedPitch);

        active = true;
        spawnCursor(screenLoc);
        buildButtonGrid(screenLoc);
        spawnTextDisplays(screenLoc);
        hideEntitiesFromOthers();
        tickTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);

        hoveredButtonId = null;
    }

    public void deactivate() {
        active = false;

        if (tickTask != null) { tickTask.cancel(); tickTask = null; }

        try { player.leaveVehicle(); } catch (Throwable ignored) {}
        try { CameraLock.setCamera(player, player.getEntityId()); } catch (Throwable ignored) {}

        if (cursorDisplay != null) {
            cursorDisplay.remove();
            cursorDisplay = null;
        }
        textDisplays.values().forEach(Entity::remove);
        textDisplays.clear();
        buttonCells.clear();

        if (cameraStand != null) {
            cameraStand.remove();
            cameraStand = null;
        }

        player.teleport(originalLocation);
        player.setGameMode(originalGameMode);

        hoveredButtonId = null;
    }

    public void updateCursor(float yaw, float pitch) {
        if (!isActive()) return;

        float relYaw = wrapDegrees(yaw - fixedYaw);
        float relPitch = pitch - fixedPitch;

        cursorOffsetX = relYaw * SENSITIVITY;
        cursorOffsetY = -relPitch * SENSITIVITY;

        updateCursorPosition();
    }

    private void updateCursorPosition() {
        Location screenLoc = config.screenLocation();
        double radius = config.radius();
        int face = config.face();
        double zBase = radius * face;
        Location cursorLoc = screenLoc.clone().add(cursorOffsetX, cursorOffsetY - 0.2, zBase);

        int cursorX = (int) Math.floor(cursorLoc.getX());
        int cursorY = (int) Math.floor(cursorLoc.getY());
        int cursorZ = (int) Math.floor(cursorLoc.getZ());
        GridCell cursorCell = new GridCell(cursorX, cursorY, cursorZ);

        String newHover = null;
        for (var entry : buttonCells.entrySet()) {
            if (entry.getValue().contains(cursorCell)) {
                newHover = entry.getKey();
                break;
            }
        }

        String finalNewHover = newHover;
        boolean hoverChanged = !Objects.equals(newHover, hoveredButtonId);

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!isActive()) return;
            cursorDisplay.teleport(cursorLoc);

            if (debug) {
                float standYaw = cameraStand != null ? cameraStand.getLocation().getYaw() : 0;
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(
                        "§7[§bDebug§7] §fCursor: §e" + String.format("%.2f", cursorLoc.getX())
                        + "§7, §e" + String.format("%.2f", cursorLoc.getY())
                        + "  §7Stand: §e" + String.format("%.1f", standYaw)));
            }

            if (hoverChanged) {
                hoveredButtonId = finalNewHover;
                updateTextDisplays();
            }
        });
    }

    public void handleClick() {
        if (!isActive()) return;
        if (hoveredButtonId == null) return;

        MenuButton button = config.buttons().stream()
                .filter(b -> b.id().equals(hoveredButtonId))
                .findFirst().orElse(null);
        if (button == null) return;

        switch (button.type()) {
            case PULL, PULL_MORE -> {
                int amount = button.amount();
                plugin.getLogger().info(player.getName() + " pulled x" + amount + " from GachaBox!");
                player.sendMessage("§a[GachaBox] §fPulling x" + amount + "...");
            }
            case BACK -> deactivate();
        }
    }

    public boolean isActive() {
        return active;
    }

    public float getFixedYaw() { return fixedYaw; }
    public float getFixedPitch() { return fixedPitch; }
    public Location getLockLocation() { return config.screenLocation(); }
    public void toggleDebug() { this.debug = !this.debug; }
    public boolean isDebug() { return debug; }

    private void spawnCursor(Location screenLoc) {
        int face = config.face();
        Location cursorLoc = screenLoc.clone().add(0, 0, config.radius() * face);
        cursorDisplay = screenLoc.getWorld().spawn(cursorLoc, ItemDisplay.class, display -> {
            display.setItemStack(new ItemStack(config.cursorItem()));
            display.setInterpolationDuration(1);
            display.setBillboard(Display.Billboard.CENTER);
            Vector3f scale = new Vector3f(
                (float) config.cursorScale().getX(),
                (float) config.cursorScale().getY(),
                (float) config.cursorScale().getZ()
            );
            display.setTransformation(new Transformation(new Vector3f(), new AxisAngle4f(), scale, new AxisAngle4f()));
            try {
                display.setBrightness(new org.bukkit.entity.Display.Brightness(15, 15));
            } catch (NoSuchMethodError ignored) {}
        });
    }

    private void buildButtonGrid(Location screenLoc) {
        int face = config.face();
        int gridZ = (int) Math.floor(screenLoc.getZ() + config.radius() * face);

        for (MenuButton button : config.buttons()) {
            Set<GridCell> cells = new HashSet<>();
            for (int h = 0; h < button.height(); h++) {
                for (int w = 0; w < button.width(); w++) {
                    int cellX = (int) Math.floor(screenLoc.getX()) + button.x() + (w * face);
                    int cellY = (int) Math.floor(screenLoc.getY()) + button.y() + h;
                    cells.add(new GridCell(cellX, cellY, gridZ));
                }
            }
            buttonCells.put(button.id(), cells);
        }
    }

    private void spawnTextDisplays(Location screenLoc) {
        int face = config.face();
        double lineSpacing = config.lineSpacing();
        double topShifting = config.topShifting();
        double zBase = screenLoc.getZ() + config.radius() * face;

        textDisplays.clear();
        int n = 1;
        for (MenuButton button : config.buttons()) {
            double offsetX = ((button.width() - 1) / 2.0 * face * -1);
            double offsetY = (n * (lineSpacing * -1)) - (topShifting * -1);

            Location textLoc = screenLoc.clone();
            textLoc.setX(screenLoc.getX() + button.x() + offsetX);
            textLoc.setY(screenLoc.getY() + button.y() + offsetY);
            textLoc.setZ(zBase);
            textLoc.setYaw(fixedYaw);
            textLoc.setPitch(0);

            TextDisplay textDisplay = screenLoc.getWorld().spawn(textLoc, TextDisplay.class, td -> {
                td.setText(button.text());
                td.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
                td.setLineWidth(8);
                td.setSeeThrough(true);
                try {
                    td.setAlignment(TextDisplay.TextAlignment.CENTER);
                } catch (NoSuchMethodError ignored) {}
                td.setTransformation(new Transformation(
                    new Vector3f(),
                    new AxisAngle4f(),
                    new Vector3f(2, 2, 2),
                    new AxisAngle4f()
                ));
            });

            textDisplays.put(button.id(), textDisplay);
            n++;
        }
    }

    private void updateTextDisplays() {
        for (MenuButton button : config.buttons()) {
            TextDisplay td = textDisplays.get(button.id());
            if (td == null) continue;

            boolean hovered = button.id().equals(hoveredButtonId);
            td.setText(hovered ? button.hoverText() : button.text());
        }
    }

    private void hideEntitiesFromOthers() {
        List<Entity> entities = new ArrayList<>();
        if (cursorDisplay != null) entities.add(cursorDisplay);
        entities.addAll(textDisplays.values());
        if (cameraStand != null) entities.add(cameraStand);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.equals(player)) continue;
            for (Entity entity : entities) {
                online.hideEntity(plugin, entity);
            }
        }
    }

    private void tick() {
        if (!isActive() || cameraStand == null || !player.isOnline()) {
            plugin.getServer().getScheduler().runTask(plugin, this::deactivate);
        }
    }

    public static float wrapDegrees(float deg) {
        deg %= 360f;
        if (deg >= 180f) deg -= 360f;
        if (deg < -180f) deg += 360f;
        return deg;
    }
}
