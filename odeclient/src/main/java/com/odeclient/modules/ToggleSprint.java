package com.odeclient.modules;

import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;

public class ToggleSprint extends Module {
    public ToggleSprint() {
        super("Auto Sprint", "Sprints automatically while you walk forward", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        mc.options.sprintKey.setPressed(mc.options.forwardKey.isPressed() && !mc.player.isSneaking());
    }

    @Override
    public void onDisable() {
        MinecraftClient.getInstance().options.sprintKey.setPressed(false);
    }
}
