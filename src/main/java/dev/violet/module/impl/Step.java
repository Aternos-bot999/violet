package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class Step extends Module {
    private final Setting.Slider value = add(new Setting.Slider("Height", 1.0, 0.6, 2.5, 0.1));

    public Step() {
        super("Step", Category.MOVEMENT);
        listen(TickEvent.class, e -> apply(e.mc(), value.value));
    }

    private void apply(Minecraft mc, double v) {
        if (mc.player != null) mc.player.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(v);
    }

    @Override protected void onDisable() { apply(Minecraft.getInstance(), 0.6); }
}
