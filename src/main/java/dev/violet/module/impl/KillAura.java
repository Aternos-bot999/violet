package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import java.util.Comparator;

public class KillAura extends Module {
    private final Setting.Slider range = add(new Setting.Slider("Range", 3, 2, 6, 0.5));
    private final Setting.Mode targets = add(new Setting.Mode("Targets", "Players", "Monsters", "Both"));

    public KillAura() {
        super("KillAura", Category.PLAYER);
        listen(TickEvent.class, e -> {
            var mc = e.mc();
            var me = mc.player;
            if (mc.gui.screen() != null || me.isSpectator() || me.getAttackStrengthScale(0) < 1) return;
            mc.level.getEntitiesOfClass(LivingEntity.class, me.getBoundingBox().inflate(range.value),
                    t -> t != me && t.isAlive() && !FriendGuard.isFriend(t) && me.distanceTo(t) <= range.value && wanted(t))
                .stream().min(Comparator.comparingDouble(me::distanceTo))
                .ifPresent(t -> {
                    mc.gameMode.attack(me, t);
                    me.swing(InteractionHand.MAIN_HAND);
                });
        });
    }

    private boolean wanted(LivingEntity t) {
        boolean player = t instanceof Player, monster = t instanceof Enemy;
        return switch (targets.get()) {
            case "Players" -> player;
            case "Monsters" -> monster;
            default -> player || monster;
        };
    }
}
