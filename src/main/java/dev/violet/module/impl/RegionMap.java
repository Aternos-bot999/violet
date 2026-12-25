package dev.violet.module.impl;

import dev.violet.module.HudModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small top-down map of nearby chunks: brighter = more player-like blocks. North is up. */
public class RegionMap extends HudModule {
    private static final int R = 8, CELL = 5;

    public RegionMap() { super("Region map", 120, 4); }

    @Override public void draw(GuiGraphicsExtractor ctx) {
        width = height = (2 * R + 1) * CELL;
        ctx.fill(x, y, x + width, y + height, 0xB0101014);
        int cx = mc.player.getBlockX() >> 4, cz = mc.player.getBlockZ() >> 4;
        for (int dx = -R; dx <= R; dx++)
            for (int dz = -R; dz <= R; dz++) {
                var chunk = mc.level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (chunk == null) continue;
                long score = SusChunks.score(chunk);
                int color = score == 0 ? 0xFF2A2A34 : score < 4 ? 0xFF6A3AA0 : score < 10 ? 0xFFFF4FD8 : 0xFFFFCC00;
                if (dx == 0 && dz == 0) color = 0xFFFFFFFF;
                int px = x + (dx + R) * CELL, py = y + (dz + R) * CELL;
                ctx.fill(px, py, px + CELL - 1, py + CELL - 1, color);
            }
    }
}
