package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.List;

public class SpeedHud extends Module {
    private double lastX, lastZ, bps;
    private boolean hasLast;

    public SpeedHud() {
        super("Speed HUD", "Your speed in blocks per second", Category.HUD);
        anchor = Anchor.LEFT;
    }

    @Override
    public void onEnable() {
        hasLast = false;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) {
            hasLast = false;
            return;
        }
        double x = mc.player.getX();
        double z = mc.player.getZ();
        if (hasLast) {
            bps = Math.hypot(x - lastX, z - lastZ) * 20.0;
        }
        lastX = x;
        lastZ = z;
        hasLast = true;
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        return HudUtil.box(ctx, mc, x, y, List.of(Text.literal(String.format("Speed: %.1f b/s", bps))));
    }
}
