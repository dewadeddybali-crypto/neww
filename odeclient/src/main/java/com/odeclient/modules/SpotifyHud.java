package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Reads the title of the Spotify desktop window (Windows only), which shows
 * "Artist - Song" while playing. No login or API key needed.
 */
public class SpotifyHud extends Module {
    private static final boolean WINDOWS =
            System.getProperty("os.name", "").toLowerCase().contains("win");

    private static final String SCRIPT =
            "[Console]::OutputEncoding=[Text.Encoding]::UTF8;"
            + "(Get-Process Spotify -ErrorAction SilentlyContinue | "
            + "Where-Object { $_.MainWindowTitle } | Select-Object -First 1).MainWindowTitle";

    private volatile String title = "";
    private ScheduledExecutorService exec;

    public SpotifyHud() {
        super("Spotify HUD", "Shows the song playing in Spotify (Windows)", Category.HUD);
        anchor = Anchor.LEFT;
    }

    @Override
    public void onEnable() {
        if (!WINDOWS) return;
        exec = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "OdeClient-Spotify");
            t.setDaemon(true);
            return t;
        });
        exec.scheduleWithFixedDelay(this::poll, 0, 3, TimeUnit.SECONDS);
    }

    @Override
    public void onDisable() {
        if (exec != null) {
            exec.shutdownNow();
            exec = null;
        }
    }

    private void poll() {
        try {
            Process p = new ProcessBuilder("powershell", "-NoProfile", "-WindowStyle", "Hidden",
                    "-Command", SCRIPT).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            p.waitFor(5, TimeUnit.SECONDS);
            title = out;
        } catch (Exception e) {
            title = "";
        }
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        List<Text> lines = new ArrayList<>();
        lines.add(Text.literal("Spotify").formatted(Formatting.GREEN, Formatting.BOLD));

        if (!WINDOWS) {
            lines.add(Text.literal("Windows only"));
        } else {
            String t = title;
            if (t == null || t.isBlank()) {
                lines.add(Text.literal("Not running"));
            } else if (t.equals("Spotify") || t.startsWith("Spotify ")) {
                lines.add(Text.literal("Paused"));
            } else {
                lines.add(Text.literal(mc.textRenderer.trimToWidth(t, 180)));
            }
        }
        return HudUtil.box(ctx, mc, x, y, lines);
    }
}
