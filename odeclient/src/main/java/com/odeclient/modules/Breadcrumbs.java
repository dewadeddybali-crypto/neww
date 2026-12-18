package com.odeclient.modules;

import com.odeclient.module.Category;
import com.odeclient.module.Module;
import com.odeclient.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Tracks the player's recent path. Positions are kept in memory only
 * (not rendered through world geometry) for use by a future trail overlay.
 */
public class Breadcrumbs extends Module {
    private final NumberSetting maxPoints = add(new NumberSetting("Max points", 200, 20, 2000, 20));
    public final Deque<Vec3d> trail = new ArrayDeque<>();

    public Breadcrumbs() {
        super("Breadcrumbs", "Remembers your recent path this session", Category.WORLD);
    }

    @Override
    public void onEnable() {
        trail.clear();
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        Vec3d pos = mc.player.getPos();
        if (trail.isEmpty() || trail.peekLast().squaredDistanceTo(pos) > 1.0) {
            trail.addLast(pos);
            while (trail.size() > maxPoints.intValue()) trail.pollFirst();
        }
    }

    @Override
    public java.util.List<String> infoLines() {
        return java.util.List.of("Points stored: " + trail.size());
    }
}
