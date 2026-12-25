package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;

public class Fly extends Module {
    private final Setting.Slider speed = add(new Setting.Slider("Speed", 1, 0.5, 5, 0.5));

    public Fly() {
        super("Fly", Category.MOVEMENT);
        listen(TickEvent.class, e -> {
            var a = e.mc().player.getAbilities();
            a.flying = true;
            a.setFlyingSpeed((float) (0.05 * speed.value));
        });
    }

    @Override protected void onDisable() {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        if (!p.isCreative() && !p.isSpectator()) p.getAbilities().flying = false;
        p.getAbilities().setFlyingSpeed(0.05f);
    }
}
