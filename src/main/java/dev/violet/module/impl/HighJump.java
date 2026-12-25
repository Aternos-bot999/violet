package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class HighJump extends Module {
    private final Setting.Slider value = add(new Setting.Slider("Strength", 0.6, 0.42, 1.5, 0.1));

    public HighJump() {
        super("High jump", Category.MOVEMENT);
        listen(TickEvent.class, e -> apply(e.mc(), value.value));
    }

    private void apply(Minecraft mc, double v) {
        if (mc.player != null) mc.player.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(v);
    }

    @Override protected void onDisable() { apply(Minecraft.getInstance(), 0.42); }
}
