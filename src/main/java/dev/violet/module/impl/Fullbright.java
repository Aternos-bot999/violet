package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.*;

/** Client-side night vision, no mixins needed. */
public class Fullbright extends Module {
    public Fullbright() {
        super("Fullbright", Category.RENDER);
        listen(TickEvent.class, e -> {
            if (!e.mc().player.hasEffect(MobEffects.NIGHT_VISION))
                e.mc().player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
        });
    }

    @Override protected void onDisable() {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        var effect = player.getEffect(MobEffects.NIGHT_VISION);
        if (effect != null && effect.isInfiniteDuration()) player.removeEffect(MobEffects.NIGHT_VISION);
    }
}
