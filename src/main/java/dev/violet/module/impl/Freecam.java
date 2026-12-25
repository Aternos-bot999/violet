package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

/** Moves only the camera. The player stays where it is. */
public class Freecam extends Module {
    private final Setting.Slider speed = add(new Setting.Slider("Speed", 0.5, 0.1, 2, 0.1));
    private ArmorStand camera;

    public Freecam() {
        super("Freecam", Category.RENDER);
        listen(TickEvent.class, e -> tick(e.mc()));
    }

    private void tick(Minecraft mc) {
        var me = mc.player;
        if (camera == null || camera.level() != mc.level) {
            camera = new ArmorStand(mc.level, me.getX(), me.getEyeY() - 1.7, me.getZ());
            mc.setCameraEntity(camera);
        }
        camera.setOldPosAndRot();
        camera.yHeadRotO = camera.getYHeadRot();
        camera.setYRot(me.getYRot());
        camera.setYHeadRot(me.getYRot());
        camera.setXRot(me.getXRot());
        if (mc.gui.screen() != null) return;

        var o = mc.options;
        double forward = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double side = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
        double up = (o.keyJump.isDown() ? 1 : 0) - (o.keyShift.isDown() ? 1 : 0);
        double yaw = Math.toRadians(me.getYRot());
        var move = new Vec3(side * Math.cos(yaw) - forward * Math.sin(yaw), up,
                            forward * Math.cos(yaw) + side * Math.sin(yaw));
        camera.setPos(camera.position().add(move.scale(speed.value)));
    }

    @Override protected void onDisable() {
        var mc = Minecraft.getInstance();
        if (mc.player != null) mc.setCameraEntity(mc.player);
        camera = null;
    }
}
