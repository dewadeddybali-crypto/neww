package com.odeclient.module;

import com.odeclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public enum Anchor { NONE, LEFT, RIGHT, FREE }

    public final String name;
    public final String description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public Anchor anchor = Anchor.NONE;

    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void onEnable() {}

    public void onDisable() {}

    public void onTick(MinecraftClient mc) {}

    /** Draw on the HUD. LEFT/RIGHT modules return the height they used. */
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        return 0;
    }

    /** Extra text shown under the settings in the menu. */
    public List<String> infoLines() {
        return List.of();
    }
}
