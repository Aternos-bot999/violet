package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.InteractionHand;
import java.util.Comparator;

/** Sword PvP: approach, strafe, jump and hit on the way down (critical hit). */
public class SwordBot extends Module {
    private boolean active;
    private int ticks;

    public SwordBot() {
        super("Sword PvP bot", Category.PLAYER);
        listen(TickEvent.class, e -> tick(e.mc()));
    }

    private void tick(Minecraft mc) {
        var me = mc.player;
        var target = mc.level.players().stream()
            .filter(p -> p != me && p.isAlive() && !FriendGuard.isFriend(p) && !p.isCreative() && !p.isSpectator() && me.distanceTo(p) < 16)
            .min(Comparator.comparingDouble(me::distanceTo)).orElse(null);
        if (target == null || mc.gui.screen() != null || me.isSpectator()) { stop(mc); return; }

        active = true;
        ticks++;
        float dist = me.distanceTo(target);
        me.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        mc.options.keyUp.setDown(dist > 2.5);
        mc.options.keyLeft.setDown(dist < 4 && ticks / 20 % 2 == 0);
        mc.options.keyRight.setDown(dist < 4 && ticks / 20 % 2 == 1);
        mc.options.keyJump.setDown(dist < 3.5);
        boolean falling = !me.onGround() && me.getDeltaMovement().y < 0;
        if (dist <= 3 && falling && me.hasLineOfSight(target) && me.getAttackStrengthScale(0) >= 0.95f) {
            mc.gameMode.attack(me, target);
            me.swing(InteractionHand.MAIN_HAND);
        }
    }

    private void stop(Minecraft mc) {
        if (!active) return;
        active = false;
        for (var key : new net.minecraft.client.KeyMapping[]{mc.options.keyUp, mc.options.keyLeft,
                mc.options.keyRight, mc.options.keyJump}) key.setDown(false);
    }

    @Override protected void onDisable() { stop(Minecraft.getInstance()); }
}
