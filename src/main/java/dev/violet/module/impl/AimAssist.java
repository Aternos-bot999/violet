package dev.violet.module.impl;

import dev.violet.event.*;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import java.util.Comparator;

/** While you hold attack, gently turns toward the nearest player in front of you. */
public class AimAssist extends Module {
    private final Setting.Slider strength = add(new Setting.Slider("Strength", 0.2, 0.05, 1, 0.05));
    private final Setting.Slider cone = add(new Setting.Slider("Angle", 45, 10, 180, 5));

    public AimAssist() {
        super("Aim assist", Category.PLAYER);
        listen(TickEvent.class, e -> {
            var mc = e.mc();
            var me = mc.player;
            if (mc.gui.screen() != null || !mc.options.keyAttack.isDown()) return;
            mc.level.players().stream()
                .filter(p -> p != me && p.isAlive() && !FriendGuard.isFriend(p) && !p.isSpectator() && me.distanceTo(p) < 6
                        && me.hasLineOfSight(p) && Math.abs(yawTo(me, p)) <= cone.value)
                .min(Comparator.comparingDouble(me::distanceTo))
                .ifPresent(p -> me.setYRot(me.getYRot() + (float) (yawTo(me, p) * strength.value)));
        });
    }

    private static float yawTo(net.minecraft.world.entity.Entity from, net.minecraft.world.entity.Entity to) {
        float yaw = (float) Math.toDegrees(Math.atan2(to.getZ() - from.getZ(), to.getX() - from.getX())) - 90;
        return Mth.wrapDegrees(yaw - from.getYRot());
    }
}
