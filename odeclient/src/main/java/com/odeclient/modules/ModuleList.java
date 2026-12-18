package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.ModuleManager;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ModuleList extends Module {
    public ModuleList() {
        super("Module List", "Lists enabled modules (top-right)", Category.HUD);
        anchor = Anchor.RIGHT;
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        List<Module> on = new ArrayList<>();
        for (Module m : ModuleManager.modules) if (m.isEnabled()) on.add(m);
        on.sort(Comparator.comparingInt((Module m) -> -mc.textRenderer.getWidth(m.name)));

        int cy = y;
        for (Module m : on) {
            int w = mc.textRenderer.getWidth(m.name);
            ctx.fill(x - w - 8, cy, x, cy + 11, HudUtil.BG);
            ctx.fill(x - 2, cy, x, cy + 11, HudUtil.ACCENT);
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(m.name), x - w - 5, cy + 2, 0xFFFFFFFF);
            cy += 11;
        }
        return cy - y;
    }
}
