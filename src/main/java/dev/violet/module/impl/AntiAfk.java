package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.world.InteractionHand;

/** Every few seconds: turn a little, swing and jump. */
public class AntiAfk extends Module {
    private final Setting.Slider seconds = add(new Setting.Slider("Interval (s)", 30, 5, 120, 5));
    private int ticks;

    public AntiAfk() {
        super("Anti AFK", Category.MISC);
        listen(TickEvent.class, e -> {
            if (++ticks < seconds.value * 20) return;
            ticks = 0;
            var p = e.mc().player;
            p.setYRot(p.getYRot() + 30);
            p.swing(InteractionHand.MAIN_HAND);
            if (p.onGround()) p.jumpFromGround();
        });
    }
}
