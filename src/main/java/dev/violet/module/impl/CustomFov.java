package dev.violet.module.impl;

import dev.violet.event.*;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;

/** Field of view from 30 to 140; restores yours when off. */
public class CustomFov extends Module {
    private final Setting.Slider fov = add(new Setting.Slider("FOV", 120, 30, 140, 1));
    private int previous;

    public CustomFov() {
        super("Custom FOV", Category.RENDER);
        listen(TickEvent.class, e -> apply((int) fov.value));
    }

    @Override protected void onEnable() { previous = Minecraft.getInstance().options.fov().get(); }
    @Override protected void onDisable() { Minecraft.getInstance().options.fov().set(previous); }

    private static void apply(int value) {
        ((dev.violet.mixin.OptionAccessor) (Object) Minecraft.getInstance().options.fov()).violet$setValue(value);
    }
}
