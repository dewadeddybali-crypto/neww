package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

public class Keystrokes extends Module {
    public Keystrokes() {
        super("Keystrokes", "Shows WASD and jump", Category.HUD);
        anchor = Anchor.FREE;
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        int bx = 6;
        int by = ctx.getScaledWindowHeight() - 84;
        key(ctx, mc, "W", mc.options.forwardKey, bx + 20, by, 18);
        key(ctx, mc, "A", mc.options.leftKey, bx, by + 20, 18);
        key(ctx, mc, "S", mc.options.backKey, bx + 20, by + 20, 18);
        key(ctx, mc, "D", mc.options.rightKey, bx + 40, by + 20, 18);
        key(ctx, mc, "SPACE", mc.options.jumpKey, bx, by + 40, 58);
        return 0;
    }

    private void key(DrawContext ctx, MinecraftClient mc, String label, KeyBinding kb, int x, int y, int w) {
        boolean down = kb.isPressed();
        ctx.fill(x, y, x + w, y + 18, down ? 0xA0FFFFFF : HudUtil.BG);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, Text.literal(label), x + w / 2, y + 5,
                down ? 0xFF000000 : 0xFFFFFFFF);
    }
}
