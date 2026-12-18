package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import com.odeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InfoHud extends Module {
    private final BoolSetting fps = add(new BoolSetting("FPS", true));
    private final BoolSetting ping = add(new BoolSetting("Ping", true));
    private final BoolSetting coords = add(new BoolSetting("Coordinates", true));
    private final BoolSetting time = add(new BoolSetting("Clock", false));

    public InfoHud() {
        super("Info HUD", "FPS, ping, coordinates, clock", Category.HUD);
        anchor = Anchor.LEFT;
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        if (mc.player == null) return 0;
        List<Text> lines = new ArrayList<>();
        if (fps.value) lines.add(Text.literal("FPS: " + mc.getCurrentFps()));
        if (ping.value && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) lines.add(Text.literal("Ping: " + e.getLatency() + " ms"));
        }
        if (coords.value) {
            lines.add(Text.literal(String.format("XYZ: %.0f %.0f %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ())));
        }
        if (time.value) lines.add(Text.literal(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))));
        if (lines.isEmpty()) return 0;
        return HudUtil.box(ctx, mc, x, y, lines);
    }
}
