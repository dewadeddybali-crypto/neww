package com.odeclient.modules;

import com.odeclient.HudUtil;
import com.odeclient.module.Category;
import com.odeclient.module.Module;
import com.odeclient.setting.BoolSetting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;

public class StaffList extends Module {
    private static final Set<String> NAMES = new ConcurrentSkipListSet<>();

    private final BoolSetting showWhenEmpty = add(new BoolSetting("Show when none online", false));

    public StaffList() {
        super("Staff List", "Shows listed staff who are online (/ode staff add <name>)", Category.HUD);
        anchor = Anchor.LEFT;
        load();
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("odeclient-staff.txt");
    }

    private static void load() {
        try {
            if (Files.exists(file())) {
                for (String line : Files.readAllLines(file())) {
                    if (!line.isBlank()) NAMES.add(line.trim());
                }
            }
        } catch (Exception ignored) {}
    }

    private static void save() {
        try {
            Files.write(file(), new ArrayList<>(NAMES));
        } catch (Exception ignored) {}
    }

    public static void add(String name) {
        NAMES.add(name);
        save();
    }

    public static void remove(String name) {
        NAMES.removeIf(n -> n.equalsIgnoreCase(name));
        save();
    }

    public static Set<String> names() {
        return new TreeSet<>(NAMES);
    }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        if (mc.getNetworkHandler() == null) return 0;

        List<String> online = new ArrayList<>();
        for (PlayerListEntry e : mc.getNetworkHandler().getPlayerList()) {
            String n = e.getProfile().name();
            for (String s : NAMES) {
                if (s.equalsIgnoreCase(n)) {
                    online.add(n);
                    break;
                }
            }
        }
        if (online.isEmpty() && !showWhenEmpty.value) return 0;

        List<Text> lines = new ArrayList<>();
        lines.add(Text.literal("Staff online (" + online.size() + ")").formatted(Formatting.RED, Formatting.BOLD));
        for (String n : online) lines.add(Text.literal(n));
        return HudUtil.box(ctx, mc, x, y, lines);
    }

    @Override
    public List<String> infoLines() {
        List<String> out = new ArrayList<>();
        out.add("Listed: " + NAMES.size() + " name(s)");
        out.add("/ode staff add <name>");
        out.add("/ode staff remove <name>");
        return out;
    }
}
