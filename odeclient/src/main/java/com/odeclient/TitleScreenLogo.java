package com.odeclient;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Draws the OdeClient logo + name on the main menu, automatically. */
public final class TitleScreenLogo {
    private TitleScreenLogo() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof TitleScreen)) return;

            ScreenEvents.afterRender(screen).register((scr, ctx, mouseX, mouseY, tickDelta) -> {
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, OdeClient.LOGO, 6, 6, 0, 0, 32, 32, 32, 32);
                ctx.drawTextWithShadow(client.textRenderer,
                        Text.literal(OdeClient.NAME).formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD),
                        44, 12, 0xFFFFFFFF);
                ctx.drawTextWithShadow(client.textRenderer,
                        Text.literal("Right Shift in game for the menu").formatted(Formatting.GRAY),
                        44, 24, 0xFFFFFFFF);
            });
        });
    }
}
