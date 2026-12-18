package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import com.odeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ItemCounter extends Module {
    private final BoolSetting totems = add(new BoolSetting("Totems", true));
    private final BoolSetting apples = add(new BoolSetting("Golden apples", true));
    private final BoolSetting crystals = add(new BoolSetting("End crystals", false));
    private final BoolSetting xp = add(new BoolSetting("XP bottles", false));

    public ItemCounter() {
        super("Item Counter", "Counts chosen items in your inventory", Category.HUD);
        anchor = Anchor.LEFT;
    }

    private static int count(PlayerInventory inv, Item item) {
        int n = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(item)) n += s.getCount();
        }
        return n;
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        if (mc.player == null) return 0;
        PlayerInventory inv = mc.player.getInventory();
        List<Text> lines = new ArrayList<>();
        if (totems.value) lines.add(Text.literal("Totems: " + count(inv, Items.TOTEM_OF_UNDYING)));
        if (apples.value) lines.add(Text.literal("Golden apples: " + count(inv, Items.GOLDEN_APPLE)));
        if (crystals.value) lines.add(Text.literal("Crystals: " + count(inv, Items.END_CRYSTAL)));
        if (xp.value) lines.add(Text.literal("XP bottles: " + count(inv, Items.EXPERIENCE_BOTTLE)));
        if (lines.isEmpty()) return 0;
        return HudUtil.box(ctx, mc, x, y, lines);
    }
}
