package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.gui.Notify;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Holds the forward key for long trips. */
public class AutoWalk extends Module {
    public AutoWalk() {
        super("Auto walk", Category.MOVEMENT);
        listen(TickEvent.class, e -> e.mc().options.keyUp.setDown(true));
    }

    @Override protected void onDisable() { Minecraft.getInstance().options.keyUp.setDown(false); }
}
