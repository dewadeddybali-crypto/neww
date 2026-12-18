package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.OdeClient;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class Watermark extends Module {
    public Watermark() {
        super("Watermark", "Logo and name on the HUD", Category.HUD);
        anchor = Anchor.LEFT;
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        Text t = Text.literal(OdeClient.NAME).formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD);
        int w = mc.textRenderer.getWidth(t);
        ctx.fill(x, y, x + w + 30, y + 20, HudUtil.BG);
        ctx.fill(x, y, x + 2, y + 20, HudUtil.ACCENT);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, OdeClient.LOGO_SMALL, x + 4, y + 2, 0, 0, 16, 16, 16, 16);
        ctx.drawTextWithShadow(mc.textRenderer, t, x + 24, y + 6, 0xFFFFFFFF);
        return 20;
    }
}
