package com.odeclient.modules;

import com.odeclient.module.Category;
import com.odeclient.module.Module;
import com.odeclient.setting.BoolSetting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Reports mob spawners found in chunks the client has already loaded.
 * It reads block entity data the server sent for rendering; it does not
 * reveal anything through walls or outside loaded chunks.
 */
public class SpawnerDetection extends Module {
    public record Finding(int x, int y, int z) {}

    private final BoolSetting chat = add(new BoolSetting("Chat alerts", true));

    private final List<Finding> findings = new CopyOnWriteArrayList<>();
    private final Set<Long> seen = ConcurrentHashMap.newKeySet();

    public SpawnerDetection() {
        super("Spawner Detection", "Reports mob spawners in loaded chunks", Category.WORLD);
    }

    public void clear() {
        findings.clear();
        seen.clear();
    }

    public void onChunk(WorldChunk chunk) {
        ChunkPos pos = chunk.getPos();
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (!(be instanceof MobSpawnerBlockEntity)) continue;
            BlockPos bp = be.getPos();
            long key = bp.asLong();
            if (!seen.add(key)) continue;

            Finding f = new Finding(bp.getX(), bp.getY(), bp.getZ());
            findings.add(f);
            report(f);
        }
    }

    private void report(Finding f) {
        String msg = "[SpawnerDetection] Spawner at " + f.x() + ", " + f.y() + ", " + f.z();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (chat.value) {
            mc.execute(() -> {
                if (mc.player != null) mc.player.sendMessage(Text.literal(msg), false);
            });
        }
        try {
            Files.writeString(FabricLoader.getInstance().getGameDir().resolve("odeclient-spawners.log"),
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
            out.add("X " + f.x() + "  Y " + f.y() + "  Z " + f.z());
        }
        return out;
    }
}
