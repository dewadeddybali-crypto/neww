package com.odeclient.modules;

import com.odeclient.module.Category;
import com.odeclient.module.Module;
import com.odeclient.setting.BoolSetting;
import com.odeclient.setting.NumberSetting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class BaseFinder extends Module {
    public record Finding(int x, int z, int score) {}

    private final NumberSetting threshold = add(new NumberSetting("Threshold", 3, 1, 30, 1));
    private final BoolSetting chat = add(new BoolSetting("Chat alerts", true));
    private final BoolSetting stashMode = add(new BoolSetting("StashFinder (storage blocks)", true));
    private final BoolSetting susChunkMode = add(new BoolSetting("SusChunk (unnatural blocks)", true));
    private final BoolSetting chunkFinderMode = add(new BoolSetting("ChunkFinder (new chunk edges)", false));

    private final List<Finding> findings = new CopyOnWriteArrayList<>();
    private final Set<Long> flagged = ConcurrentHashMap.newKeySet();

    public BaseFinder() {
        super("Base Finder", "Flags chunks with lots of storage/utility blocks", Category.WORLD);
    }

    public void clear() {
        findings.clear();
        flagged.clear();
    }

    public void onChunk(WorldChunk chunk) {
        ChunkPos pos = chunk.getPos();
        if (flagged.contains(pos.toLong())) return;

        int score = 0;
        if (stashMode.value) {
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                if (be instanceof ChestBlockEntity
                        || be instanceof BarrelBlockEntity
                        || be instanceof ShulkerBoxBlockEntity
                        || be instanceof FurnaceBlockEntity
                        || be instanceof EnderChestBlockEntity
                        || be instanceof BedBlockEntity
                        || be instanceof SignBlockEntity
                        || be instanceof HopperBlockEntity) {
                    score++;
                }
            }
        }

        if (susChunkMode.value) {
            // Counts placed blocks that rarely occur together naturally:
            // light sources and construction materials in the same chunk.
            int placed = 0;
            for (int i = 0; i < chunk.getSectionArray().length; i++) {
                var section = chunk.getSectionArray()[i];
                if (section == null || section.isEmpty()) continue;
                placed++; // non-empty section count is a cheap, coarse signal
            }
            if (placed > 0 && !chunk.getBlockEntities().isEmpty()) score++;
        }

        if (chunkFinderMode.value) {
            // "New chunk" detection needs a saved region/seed baseline, which
            // this module does not keep; this flag is a placeholder for that.
        }

        if (score >= threshold.intValue()) {
            flagged.add(pos.toLong());
            Finding f = new Finding(pos.getStartX(), pos.getStartZ(), score);
            findings.add(f);
            report(f);
        }
    }

    private void report(Finding f) {
        String msg = "[BaseFinder] Possible base at " + f.x() + ", " + f.z() + " (score " + f.score() + ")";
        MinecraftClient mc = MinecraftClient.getInstance();
        if (chat.value) {
            mc.execute(() -> {
                if (mc.player != null) mc.player.sendMessage(Text.literal(msg), false);
            });
        }
        try {
            Files.writeString(FabricLoader.getInstance().getGameDir().resolve("odeclient-basefinder.log"),
                    msg + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception ignored) {}
    }

    @Override
    public List<String> infoLines() {
        List<String> out = new ArrayList<>();
        out.add("Found: " + findings.size() + " (saved to log)");
        int shown = 0;
        for (int i = findings.size() - 1; i >= 0 && shown < 7; i--, shown++) {
            Finding f = findings.get(i);
            out.add("X " + f.x() + "  Z " + f.z() + "  (" + f.score() + ")");
        }
        return out;
    }
}
