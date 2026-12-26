package com.example.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import org.lwjgl.glfw.GLFW;

public class Visuals implements ClientModInitializer {
    static boolean hud = true, circles = true, crosshair = true;
    static int color = 0xFF55FFFF;
    private boolean wasOnGround;

    @Override
    public void onInitializeClient() {
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Visuals menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Visuals"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new MenuScreen());
            if (mc.player == null || mc.level == null) return;
            boolean onGround = mc.player.onGround();
            if (circles && wasOnGround && !onGround && mc.player.getDeltaMovement().y > 0) ring(mc);
            wasOnGround = onGround;
        });

        HudRenderCallback.EVENT.register((g, delta) -> render(g));
    }

    private void ring(Minecraft mc) {
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40;
            mc.level.addParticle(ParticleTypes.END_ROD,
                    mc.player.getX(), mc.player.yo + 0.05, mc.player.getZ(),
                    Math.cos(a) * 0.12, 0, Math.sin(a) * 0.12);
        }
    }

    private void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (hud) {
            String[] lines = {
                "FPS: " + mc.getFps(),
                String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())
            };
            for (int i = 0; i < lines.length; i++) {
                int y = 5 + i * 14;
                g.fill(4, y - 2, 10 + mc.font.width(lines[i]), y + 11, 0x90000000);
                g.fill(4, y - 2, 6, y + 11, color);
                g.drawString(mc.font, lines[i], 8, y, color, true);
            }
        }
        if (crosshair && mc.options.getCameraType().isFirstPerson()) {
            int x = g.guiWidth() / 2, y = g.guiHeight() / 2;
            g.fill(x - 7, y, x - 3, y + 1, color);
            g.fill(x + 3, y, x + 7, y + 1, color);
            g.fill(x, y - 7, x + 1, y - 3, color);
            g.fill(x, y + 3, x + 1, y + 7, color);
        }
    }
}
