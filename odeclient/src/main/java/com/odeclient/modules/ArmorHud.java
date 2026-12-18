package com.odeclient.modules;

import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorHud extends Module {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public ArmorHud() {
        super("Armor HUD", "Shows worn armor above the hotbar", Category.HUD);
        anchor = Anchor.FREE;
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        if (mc.player == null) return 0;
        int bx = ctx.getScaledWindowWidth() / 2 - 40;
        int by = ctx.getScaledWindowHeight() - 72;
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = mc.player.getEquippedStack(SLOTS[i]);
            if (stack.isEmpty()) continue;
            ctx.drawItem(stack, bx + i * 20, by);
            ctx.drawStackOverlay(mc.textRenderer, stack, bx + i * 20, by);
        }
        return 0;
    }
}
