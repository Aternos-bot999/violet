package dev.violet.module.impl;

import dev.violet.gui.Notify;
import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import net.minecraft.network.chat.Component;
import java.util.*;

/** Chat message when a player enters the area the server shows to your game. */
public class PlayerAlert extends Module {
    private final Set<UUID> near = new HashSet<>();

    public PlayerAlert() {
        super("Player alert", Category.MISC);
        listen(TickEvent.class, e -> {
            var me = e.mc().player;
            Set<UUID> now = new HashSet<>();
            for (var p : e.mc().level.players()) {
                if (p == me) continue;
                now.add(p.getUUID());
                if (near.contains(p.getUUID())) continue;
                Notify.show(Component.literal(String.format("[Violet] %s, %.0f blocks, XYZ %d %d %d",
                    p.getName().getString(), me.distanceTo(p), p.getBlockX(), p.getBlockY(), p.getBlockZ())));
            }
            near.clear();
            near.addAll(now);
        });
    }

    @Override protected void onEnable() {
        near.clear();
        Notify.show(Component.literal("Player alert is on"));
    }

    @Override protected void onDisable() { near.clear(); }
}
