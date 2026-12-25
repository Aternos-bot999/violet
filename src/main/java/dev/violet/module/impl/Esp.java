package dev.violet.module.impl;

import dev.violet.event.WorldEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.phys.AABB;

/** Boxes through walls for players, mobs, items and storage, plus player tracers. */
public class Esp extends Module {
    private final Setting.Bool players = add(new Setting.Bool("Players", true));
    private final Setting.Bool tracers = add(new Setting.Bool("Tracers", false));
    private final Setting.Bool monsters = add(new Setting.Bool("Monsters", false));
    private final Setting.Bool items = add(new Setting.Bool("Items", false));
    private final Setting.Bool storage = add(new Setting.Bool("Storage", true));
    private final Setting.Bool extra = add(new Setting.Bool("Ender/hopper", false));

    public Esp() {
        super("ESP", Category.RENDER);
        listen(WorldEvent.class, e -> draw());
    }

    private void draw() {
        var mc = Minecraft.getInstance();
        var me = mc.player;
        if (me == null || mc.level == null) return;
        var start = me.getEyePosition().add(me.getViewVector(1));
        for (var p : mc.level.players()) {
            if (p == me) continue;
            if (players.value) box(p.getBoundingBox(), 0xFFFF4466);
            if (tracers.value) Gizmos.line(start, p.position(), 0xFFFF4466).setAlwaysOnTop();
        }
        for (var entity : mc.level.entitiesForRendering()) {
            if (monsters.value && entity instanceof Enemy) box(entity.getBoundingBox(), 0xFFFFAA33);
            if (items.value && entity instanceof ItemEntity) box(entity.getBoundingBox(), 0xFF55FF88);
        }
        if (!storage.value && !extra.value) return;
        for (var chunk : Storage.chunks(mc))
            for (var be : chunk.getBlockEntities().values()) {
                if (storage.value && Storage.is(be)) box(new AABB(be.getBlockPos()), 0xFFB066FF);
                if (extra.value && (be instanceof EnderChestBlockEntity || be instanceof HopperBlockEntity))
                    box(new AABB(be.getBlockPos()), 0xFF33DDFF);
            }
    }

    private void box(AABB box, int color) {
        Gizmos.cuboid(box, GizmoStyle.stroke(color)).setAlwaysOnTop();
    }
}
