package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.gui.Notify;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;

/** Saves where you died to violet-deaths.txt. */
public class DeathPoint extends Module {
    private boolean dead;

    public DeathPoint() {
        super("Death point", Category.MISC);
        listen(TickEvent.class, e -> {
            var me = e.mc().player;
            if (!me.isDeadOrDying()) { dead = false; return; }
            if (dead) return;
            dead = true;
            String line = "Died at " + me.getBlockX() + " " + me.getBlockY() + " " + me.getBlockZ()
                + " (" + me.level().dimension().identifier().getPath() + ")";
            Notify.show(Component.literal(line));
            try {
                Files.writeString(FabricLoader.getInstance().getGameDir().resolve("violet-deaths.txt"),
                    line + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException ex) {
                Notify.show(Component.literal("Could not save the death point"));
            }
        });
    }
}
