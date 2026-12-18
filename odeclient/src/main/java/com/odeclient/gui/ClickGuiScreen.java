package com.odeclient.gui;

import com.odeclient.Config;
import com.odeclient.HudUtil;
import com.odeclient.ModuleManager;
import com.odeclient.OdeClient;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import com.odeclient.setting.BoolSetting;
import com.odeclient.setting.NumberSetting;
import com.odeclient.setting.Setting;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ClickGuiScreen extends Screen {
    private static Category cat = Category.HUD;
    private static Module selected = null;

    private int px, py, pw, ph = 232;

    public ClickGuiScreen() {
        super(Text.literal(OdeClient.NAME));
    }

    private void rebuild() {
        this.clearChildren();
        this.init();
    }

    @Override
    protected void init() {
        pw = Math.min(440, this.width - 10);
        px = (this.width - pw) / 2;
        py = Math.max(4, (this.height - ph) / 2);

        // categories
        int y = py + 50;
        for (Category c : Category.values()) {
            final Category cc = c;
            Text label = Text.literal(c.label).formatted(c == cat ? Formatting.LIGHT_PURPLE : Formatting.WHITE);
            addDrawableChild(ButtonWidget.builder(label, b -> {
                cat = cc;
                selected = null;
                rebuild();
            }).dimensions(px + 8, y, 84, 20).build());
            y += 24;
        }

        // modules
        y = py + 50;
        int mx = px + 100;
        for (Module m : ModuleManager.inCategory(cat)) {
            final Module mm = m;
            Text label = Text.literal(m.name).formatted(m.isEnabled() ? Formatting.GREEN : Formatting.GRAY);
            addDrawableChild(ButtonWidget.builder(label, b -> {
                mm.toggle();
                Config.save();
                rebuild();
            }).dimensions(mx, y, 112, 20).build());

            Text gear = Text.literal("...").formatted(m == selected ? Formatting.LIGHT_PURPLE : Formatting.WHITE);
            addDrawableChild(ButtonWidget.builder(gear, b -> {
                selected = mm;
                rebuild();
            }).dimensions(mx + 114, y, 26, 20).build());
            y += 22;
        }

        // settings of the selected module
        if (selected != null) {
            int sx = px + 254;
            int sw = pw - 254 - 8;
            y = py + 68;
            for (Setting s : selected.settings) {
                if (s instanceof BoolSetting bs) {
                    Text label = Text.literal(bs.name + ": " + (bs.value ? "ON" : "OFF"))
                            .formatted(bs.value ? Formatting.GREEN : Formatting.GRAY);
                    addDrawableChild(ButtonWidget.builder(label, b -> {
                        bs.toggle();
                        Config.save();
                        rebuild();
                    }).dimensions(sx, y, sw, 20).build());
                } else if (s instanceof NumberSetting ns) {
                    addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> {
                        ns.dec();
                        Config.save();
                        rebuild();
                    }).dimensions(sx, y, 20, 20).build());

                    ButtonWidget lab = ButtonWidget.builder(Text.literal(ns.name + ": " + ns.display()), b -> {})
                            .dimensions(sx + 22, y, sw - 44, 20).build();
                    lab.active = false;
                    addDrawableChild(lab);

                    addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
                        ns.inc();
                        Config.save();
                        rebuild();
                    }).dimensions(sx + sw - 20, y, 20, 20).build());
                }
                y += 22;
            }
        }
    }

    // Panels are drawn as part of the background so the widgets render on top of them.
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(px, py, px + pw, py + ph, 0xE0121218);
        ctx.fill(px, py, px + pw, py + 36, 0xFF1B1B2B);
        ctx.fill(px, py + 36, px + pw, py + 37, HudUtil.ACCENT);
        ctx.fill(px + 96, py + 42, px + 97, py + ph - 6, 0xFF2A2A3A);
        ctx.fill(px + 246, py + 42, px + 247, py + ph - 6, 0xFF2A2A3A);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, OdeClient.LOGO, px + 6, py + 2, 0, 0, 32, 32, 32, 32);
        ctx.drawTextWithShadow(this.textRenderer,
                Text.literal(OdeClient.NAME).formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD),
                px + 44, py + 9, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer,
                Text.literal("Esc to close").formatted(Formatting.GRAY), px + 44, py + 21, 0xFFFFFFFF);

        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Categories").formatted(Formatting.GRAY),
                px + 8, py + 40, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Modules  (click = toggle)").formatted(Formatting.GRAY),
                px + 100, py + 40, 0xFFFFFFFF);

        if (selected != null) {
            int sx = px + 254;
            ctx.drawTextWithShadow(this.textRenderer,
                    Text.literal(selected.name).formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD),
                    sx, py + 40, 0xFFFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer,
                    Text.literal(this.textRenderer.trimToWidth(selected.description, pw - 254 - 8)).formatted(Formatting.GRAY),
                    sx, py + 52, 0xFFFFFFFF);

            int iy = py + 68 + selected.settings.size() * 22 + 6;
            for (String line : selected.infoLines()) {
                if (iy > py + ph - 12) break;
                ctx.drawTextWithShadow(this.textRenderer, Text.literal(line), sx, iy, 0xFFCCCCCC);
                iy += 10;
            }
        } else {
            ctx.drawTextWithShadow(this.textRenderer,
                    Text.literal("Click ... on a module").formatted(Formatting.GRAY), px + 254, py + 40, 0xFFFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer,
                    Text.literal("to see its settings").formatted(Formatting.GRAY), px + 254, py + 52, 0xFFFFFFFF);
        }
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
