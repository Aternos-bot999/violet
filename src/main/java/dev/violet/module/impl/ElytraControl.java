package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;

/** While gliding: W flies where you look, Space goes up, Shift down, nothing hovers. */
public class ElytraControl extends Module {
    private final Setting.Slider speed = add(new Setting.Slider("Speed", 1, 0.5, 2.5, 0.1));

    public ElytraControl() {
        super("Elytra control", Category.MOVEMENT);
        listen(TickEvent.class, e -> {
            var mc = e.mc();
            var me = mc.player;
            if (!me.isFallFlying() || mc.gui.screen() != null) return;
            var o = mc.options;
            double up = (o.keyJump.isDown() ? 0.5 : 0) - (o.keyShift.isDown() ? 0.5 : 0);
            var move = o.keyUp.isDown() ? me.getLookAngle().scale(speed.value) : me.getLookAngle().scale(0);
            me.setDeltaMovement(move.add(0, up, 0));
        });
    }
}
