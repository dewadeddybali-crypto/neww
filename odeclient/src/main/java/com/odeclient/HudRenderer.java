package com.odeclient;

import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class HudRenderer {
    private HudRenderer() {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden) return;

        int left = 4;
        int right = 4;
        for (Module m : ModuleManager.modules) {
            if (!m.isEnabled()) continue;
            try {
                switch (m.anchor) {
                    case LEFT -> left += m.renderHud(ctx, mc, 4, left) + 4;
                    case RIGHT -> right += m.renderHud(ctx, mc, ctx.getScaledWindowWidth() - 4, right) + 4;
                    case FREE -> m.renderHud(ctx, mc, 0, 0);
                    default -> {}
                }
            } catch (Exception ignored) {
                // a broken HUD module must never crash the game
            }
        }
    }
}
