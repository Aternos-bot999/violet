package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

/** While gliding, fires a rocket from your main hand at a fixed interval. */
public class AutoRocket extends Module {
    private final Setting.Slider seconds = add(new Setting.Slider("Interval (s)", 4, 1, 10, 0.5));
    private int ticks;

    public AutoRocket() {
        super("Auto rocket", Category.MOVEMENT);
        listen(TickEvent.class, e -> {
            var mc = e.mc();
            var me = mc.player;
            if (!me.isFallFlying()) { ticks = 0; return; }
            if (++ticks < seconds.value * 20 || mc.gui.screen() != null
                    || !me.getMainHandItem().is(Items.FIREWORK_ROCKET)) return;
            ticks = 0;
            mc.gameMode.useItem(me, InteractionHand.MAIN_HAND);
        });
    }
}
