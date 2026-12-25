package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.InteractionHand;
import java.util.Comparator;

/** Walks to the nearest player and attacks when the cooldown is ready. */
public class FightBot extends Module {
    private final Setting.Slider search = add(new Setting.Slider("Search", 16, 4, 48, 4));
    private boolean walking;

    public FightBot() {
        super("Fight bot", Category.PLAYER);
        listen(TickEvent.class, e -> tick(e.mc()));
    }

    private void tick(Minecraft mc) {
        var me = mc.player;
        var target = mc.level.players().stream()
            .filter(p -> p != me && p.isAlive() && !FriendGuard.isFriend(p) && !p.isSpectator() && !p.isCreative()
                    && me.distanceTo(p) <= search.value)
            .min(Comparator.comparingDouble(me::distanceTo)).orElse(null);
        if (target == null || mc.gui.screen() != null || me.isSpectator()) { stop(mc); return; }

        me.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
        walking = true;
        mc.options.keyUp.setDown(me.distanceTo(target) > 2.5);
        mc.options.keyJump.setDown(me.horizontalCollision);
        if (me.distanceTo(target) <= 3 && me.hasLineOfSight(target) && me.getAttackStrengthScale(0) >= 1) {
            mc.gameMode.attack(me, target);
            me.swing(InteractionHand.MAIN_HAND);
        }
    }

    private void stop(Minecraft mc) {
        if (!walking) return;
        walking = false;
        mc.options.keyUp.setDown(false);
        mc.options.keyJump.setDown(false);
    }

    @Override protected void onDisable() { stop(Minecraft.getInstance()); }
}
