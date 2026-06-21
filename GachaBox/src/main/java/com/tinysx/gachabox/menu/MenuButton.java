package com.tinysx.gachabox.menu;

public record MenuButton(
    String id,
    ButtonType type,
    int amount,
    int x, int y,
    int width, int height,
    String text,
    String hoverText
) {}
