package com.tinysx.gachabox.menu;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.util.Vector;

import java.util.List;

public class MenuConfig {

    private final Location screenLocation;
    private final double radius;
    private final int face;
    private final Material cursorItem;
    private final Vector cursorScale;
    private final double lineSpacing;
    private final double topShifting;
    private final List<MenuButton> buttons;

    public MenuConfig(Location screenLocation, double radius, int face,
                      Material cursorItem, Vector cursorScale,
                      double lineSpacing, double topShifting,
                      List<MenuButton> buttons) {
        this.screenLocation = screenLocation;
        this.radius = radius;
        this.face = face;
        this.cursorItem = cursorItem;
        this.cursorScale = cursorScale;
        this.lineSpacing = lineSpacing;
        this.topShifting = topShifting;
        this.buttons = buttons;
    }

    public Location screenLocation() { return screenLocation.clone(); }
    public double radius() { return radius; }
    public int face() { return face; }
    public Material cursorItem() { return cursorItem; }
    public Vector cursorScale() { return cursorScale; }
    public double lineSpacing() { return lineSpacing; }
    public double topShifting() { return topShifting; }
    public List<MenuButton> buttons() { return buttons; }
}
