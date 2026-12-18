package com.odeclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.List;

public final class HudUtil {
    public static final int ACCENT = 0xFF8A5CF6;
    public static final int BG = 0x90000000;

    private HudUtil() {}

    /** Draws a translucent box with an accent bar and the given lines. Returns its height. */
    public static int box(DrawContext ctx, MinecraftClient mc, int x, int y, List<Text> lines) {
        TextRenderer tr = mc.textRenderer;
        int w = 0;
        for (Text t : lines) w = Math.max(w, tr.getWidth(t));
        int h = lines.size() * 10 + 4;
        ctx.fill(x, y, x + w + 10, y + h, BG);
        ctx.fill(x, y, x + 2, y + h, ACCENT);
        int ty = y + 3;
        for (Text t : lines) {
            ctx.drawTextWithShadow(tr, t, x + 6, ty, 0xFFFFFFFF);
            ty += 10;
        }
        return h;
    }
}
