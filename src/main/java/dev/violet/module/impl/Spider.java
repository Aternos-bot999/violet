package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Climb walls by walking into them. */
public class Spider extends Module {
    public Spider() {
        super("Spider", Category.MOVEMENT);
        listen(TickEvent.class, e -> {
            var me = e.mc().player;
            if (!me.horizontalCollision) return;
            Vec3 v = me.getDeltaMovement();
            me.setDeltaMovement(v.x, 0.2, v.z);
        });
    }
}
