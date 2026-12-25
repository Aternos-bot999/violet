package dev.violet.module.impl;

import dev.violet.event.*;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Makes other players' hitboxes wider on your client. */
public class HitboxExpander extends Module {
    private final Setting.Slider extra = add(new Setting.Slider("Extra size", 0.2, 0.1, 1, 0.1));

    public HitboxExpander() {
        super("Hitbox expander", Category.PLAYER);
        listen(TickEvent.class, e -> resize(e.mc(), extra.value));
    }

    private void resize(Minecraft mc, double by) {
        if (mc.level == null) return;
        for (Player p : mc.level.players())
            if (p != mc.player)
                p.setBoundingBox(p.getDimensions(p.getPose()).makeBoundingBox(p.position()).inflate(by, 0, by));
    }

    @Override protected void onDisable() { resize(Minecraft.getInstance(), 0); }
}
