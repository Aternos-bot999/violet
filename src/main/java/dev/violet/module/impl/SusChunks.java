package dev.violet.module.impl;

import dev.violet.event.*;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

/** Outlines loaded chunks that look used by players (storage, furnaces, signs...). */
public class SusChunks extends Module {
    private final Setting.Slider minimum = add(new Setting.Slider("Min score", 4, 1, 30, 1));

    public SusChunks() {
        super("Sus chunks", Category.RENDER);
        listen(WorldEvent.class, e -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null) return;
            double y = mc.player.getY() - 1;
            for (var chunk : Storage.chunks(mc)) {
                if (score(chunk) < minimum.value) continue;
                int x = chunk.getPos().getMiddleBlockX() - 7, z = chunk.getPos().getMiddleBlockZ() - 7;
                Gizmos.cuboid(new AABB(x, y, z, x + 16, y + 0.1, z + 16), GizmoStyle.stroke(0xFFFFCC00))
                    .setAlwaysOnTop();
            }
        });
    }

    static long score(LevelChunk chunk) {
        return chunk.getBlockEntities().values().stream().filter(b -> Storage.is(b)
            || b instanceof AbstractFurnaceBlockEntity || b instanceof HopperBlockEntity
            || b instanceof BrewingStandBlockEntity || b instanceof SignBlockEntity).count();
    }
}
