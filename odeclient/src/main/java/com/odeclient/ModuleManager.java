package com.odeclient;

import com.odeclient.module.Category;
import com.odeclient.module.Module;
import com.odeclient.modules.*;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    public static final List<Module> modules = new ArrayList<>();
    public static BaseFinder baseFinder;
    public static SpawnerDetection spawnerDetection;

    private ModuleManager() {}

    public static void init() {
        baseFinder = new BaseFinder();
        spawnerDetection = new SpawnerDetection();

        modules.add(new Watermark());
        modules.add(new InfoHud());
        modules.add(new SpotifyHud());
        modules.add(new StaffList());
        modules.add(new Keystrokes());
        modules.add(new ArmorHud());
        modules.add(new SpeedHud());
        modules.add(new DirectionHud());
        modules.add(new ItemCounter());
        modules.add(new ModuleList());
        modules.add(new Fullbright());
        modules.add(new ToggleSprint());
        modules.add(new Freelook());
        modules.add(new Breadcrumbs());
        modules.add(baseFinder);
        modules.add(spawnerDetection);

        // defaults (a saved config overrides these)
        for (String n : new String[]{"Watermark", "Info HUD", "Speed HUD", "Direction HUD", "Armor HUD", "Module List"}) {
            get(n).setEnabled(true);
        }
    }

    public static Module get(String name) {
        for (Module m : modules) if (m.name.equals(name)) return m;
        return null;
    }

    public static List<Module> inCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.category == c) out.add(m);
        return out;
    }

    public static void tick(MinecraftClient mc) {
        for (Module m : modules) if (m.isEnabled()) m.onTick(mc);
    }
}
