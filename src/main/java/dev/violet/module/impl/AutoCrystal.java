package dev.violet.module.impl;

import dev.violet.gui.Notify;
import net.minecraft.network.chat.Component;
import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;

/** Places crystals next to the nearest enemy and breaks them. Hold crystals in your main hand. */
public class AutoCrystal extends Module {
    private final Setting.Slider delay = add(new Setting.Slider("Delay (ticks)", 4, 1, 20, 1));
    private final Setting.Slider safe = add(new Setting.Slider("Min self dist", 3, 0, 5, 0.5));
    private int ticks;
    private String last = "";

    /** Popup only when the reason changes, so it does not spam. */
    private void status(String text) {
        if (!text.equals(last)) Notify.show(Component.literal("Auto crystal: " + text));
        last = text;
    }

    @Override protected void onEnable() { last = ""; }

    public AutoCrystal() {
        super("Auto crystal", Category.PLAYER);
        listen(TickEvent.class, e -> { if (++ticks % (int) delay.value == 0) tick(e.mc()); });
    }

    private void tick(Minecraft mc) {
        var me = mc.player;
        if (mc.gui.screen() != null) return;
        if (!me.getMainHandItem().is(Items.END_CRYSTAL)) { status("hold end crystals in your main hand"); return; }
        Player target = mc.level.players().stream()
            .filter(p -> p != me && p.isAlive() && !FriendGuard.isFriend(p) && !p.isCreative() && !p.isSpectator() && me.distanceTo(p) < 8)
            .min(java.util.Comparator.comparingDouble(me::distanceTo)).orElse(null);
        if (target == null) { status("no survival player within 8 blocks"); return; }

        for (var crystal : mc.level.getEntitiesOfClass(EndCrystal.class, target.getBoundingBox().inflate(3))) {
            if (me.distanceTo(crystal) < safe.value || me.distanceTo(crystal) > 4.5) continue;
            mc.gameMode.attack(me, crystal);
            me.swing(InteractionHand.MAIN_HAND);
            return;
        }
        BlockPos feet = target.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-3, -2, -3), feet.offset(3, 0, 3))) {
            var state = mc.level.getBlockState(pos);
            if (!state.is(Blocks.OBSIDIAN) && !state.is(Blocks.BEDROCK)) continue;
            BlockPos above = pos.above();
            Vec3 top = Vec3.atCenterOf(pos).add(0, 0.5, 0);
            if (!mc.level.isEmptyBlock(above) || !mc.level.getEntities(null, new AABB(above)).isEmpty()) continue;
            if (me.getEyePosition().distanceTo(top) > 4.5 || me.position().distanceTo(top) < safe.value) continue;
            mc.gameMode.useItemOn(me, InteractionHand.MAIN_HAND, new BlockHitResult(top, Direction.UP, pos.immutable(), false));
            me.swing(InteractionHand.MAIN_HAND);
            status("working");
            return;
        }
        status("no usable obsidian near the target (in reach, not too close to you)");
    }
}
