package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.Direction;

import java.util.List;

public class DirectionHud extends Module {
    public DirectionHud() {
        super("Direction HUD", "Which way you are facing", Category.HUD);
        anchor = Anchor.LEFT;
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        if (mc.player == null) return 0;
        Direction d = mc.player.getHorizontalFacing();
        String label = switch (d) {
            case NORTH -> "North (-Z)";
            case SOUTH -> "South (+Z)";
            case EAST -> "East (+X)";
            case WEST -> "West (-X)";
            default -> d.asString();
        };
        return HudUtil.box(ctx, mc, x, y, List.of(Text.literal("Facing: " + label)));
    }
}
