package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

/** Attacks whatever living entity is under the crosshair. */
public class TriggerBot extends Module {
    public TriggerBot() {
        super("Trigger bot", Category.PLAYER);
        listen(TickEvent.class, e -> {
            var mc = e.mc();
            var me = mc.player;
            if (mc.gui.screen() != null || me.getAttackStrengthScale(0) < 1) return;
            if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity t && t.isAlive() && !FriendGuard.isFriend(t)) {
                mc.gameMode.attack(me, t);
                me.swing(InteractionHand.MAIN_HAND);
            }
        });
    }
}
