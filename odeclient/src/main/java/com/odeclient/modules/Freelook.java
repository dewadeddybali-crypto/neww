package com.odeclient.modules;

import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Hold the bound key to look around without turning your character's body,
 * similar to the free-look found in many vanilla-friendly clients.
 */
public class Freelook extends Module {
    public final KeyBinding key = new KeyBinding("key.odeclient.freelook",
            InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "OdeClient");

    private float lastBodyYaw;
    private boolean wasHeld;

    public Freelook() {
        super("Freelook", "Hold the Freelook key to look around without turning your body", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        boolean held = key.isPressed();
        if (held && !wasHeld) {
            lastBodyYaw = mc.player.getYaw();
        }
        if (held) {
            mc.player.setYaw(lastBodyYaw);
            mc.player.bodyYaw = lastBodyYaw;
        }
        wasHeld = held;
    }
}
