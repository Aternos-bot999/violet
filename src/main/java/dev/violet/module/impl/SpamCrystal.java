package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.*;

/** Hold right click on obsidian: places and breaks crystals every tick. */
public class SpamCrystal extends Module {
    public SpamCrystal() {
        super("Spam crystal", Category.PLAYER);
        listen(TickEvent.class, e -> {
            var mc = e.mc();
            var me = mc.player;
            if (mc.gui.screen() != null || !mc.options.keyUse.isDown()
                    || !me.getMainHandItem().is(Items.END_CRYSTAL)) return;
            if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof EndCrystal c) {
                mc.gameMode.attack(me, c);
                me.swing(InteractionHand.MAIN_HAND);
            } else if (mc.hitResult instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK) {
                mc.gameMode.useItemOn(me, InteractionHand.MAIN_HAND, block);
                me.swing(InteractionHand.MAIN_HAND);
            }
        });
    }
}
