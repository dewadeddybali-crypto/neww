package com.odeclient;

import com.odeclient.gui.ClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class OdeClient implements ClientModInitializer {
    public static final String NAME = "OdeClient";
    public static final Identifier LOGO = Identifier.of("odeclient", "textures/gui/logo.png");
    public static final Identifier LOGO_SMALL = Identifier.of("odeclient", "textures/gui/logo_small.png");

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        Config.load();

        // Right Shift opens the menu (rebindable in Options > Controls).
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.odeclient.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
            ModuleManager.tick(client);
        });

        ClientChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            if (ModuleManager.baseFinder.isEnabled()) ModuleManager.baseFinder.onChunk(chunk);
            if (ModuleManager.spawnerDetection.isEnabled()) ModuleManager.spawnerDetection.onChunk(chunk);
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> HudRenderer.render(ctx));

        TitleScreenLogo.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                Commands.register(dispatcher));

        System.out.println("[OdeClient] loaded");
    }
}
