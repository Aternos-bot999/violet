package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public class Speed extends Module {
    private final Setting.Slider speed = add(new Setting.Slider("Blocks per tick", 0.4, 0.3, 1.5, 0.05));

    public Speed() {
        super("Speed", Category.MOVEMENT);
        listen(TickEvent.class, e -> {
            var me = e.mc().player;
            var o = e.mc().options;
            if (e.mc().gui.screen() != null) return;
            double forward = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
            double side = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
            if (forward == 0 && side == 0) return;
            double yaw = Math.toRadians(me.getYRot()), length = Math.hypot(forward, side);
            double x = (side * Math.cos(yaw) - forward * Math.sin(yaw)) / length;
            double z = (forward * Math.cos(yaw) + side * Math.sin(yaw)) / length;
            Vec3 v = me.getDeltaMovement();
            me.setDeltaMovement(x * speed.value, v.y, z * speed.value);
        });
    }
}
