package com.example.visuals;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int[] COLORS = {0xFF55FFFF, 0xFFFF55FF, 0xFF55FF55, 0xFFFFAA00, 0xFFFFFFFF};
    private static final String[] NAMES = {"голубой", "розовый", "зелёный", "оранжевый", "белый"};
    private static int index = 0;

    public MenuScreen() {
        super(Component.literal("Visuals"));
    }

    @Override
    protected void init() {
        add(0, "HUD: " + state(Visuals.hud), () -> Visuals.hud = !Visuals.hud);
        add(1, "Круги при прыжке: " + state(Visuals.circles), () -> Visuals.circles = !Visuals.circles);
        add(2, "Прицел: " + state(Visuals.crosshair), () -> Visuals.crosshair = !Visuals.crosshair);
        add(3, "Цвет: " + NAMES[index], () -> {
            index = (index + 1) % COLORS.length;
            Visuals.color = COLORS[index];
        });
    }

    private static String state(boolean on) {
        return on ? "вкл" : "выкл";
    }

    private void add(int row, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> {
            action.run();
            rebuildWidgets();
        }).bounds(width / 2 - 90, height / 2 - 48 + row * 24, 180, 20).build());
    }
}
