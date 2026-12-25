package dev.violet.module.impl;

import net.minecraft.world.level.block.entity.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.*;

/** Shared helpers for loaded chunks. */
final class Storage {
    static boolean is(BlockEntity b) {
        return b instanceof ChestBlockEntity || b instanceof ShulkerBoxBlockEntity
            || b instanceof BarrelBlockEntity;
    }

    static List<LevelChunk> chunks(Minecraft mc) {
        List<LevelChunk> out = new ArrayList<>();
        int r = mc.options.getEffectiveRenderDistance();
        int cx = mc.player.getBlockX() >> 4, cz = mc.player.getBlockZ() >> 4;
        for (int x = -r; x <= r; x++)
            for (int z = -r; z <= r; z++) {
                LevelChunk c = mc.level.getChunkSource().getChunkNow(cx + x, cz + z);
                if (c != null) out.add(c);
            }
        return out;
    }
}
