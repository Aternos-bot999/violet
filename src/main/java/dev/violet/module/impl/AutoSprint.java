package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;

public class AutoSprint extends Module {
    public AutoSprint() {
        super("Auto sprint", Category.MOVEMENT);
        listen(TickEvent.class, e -> {
            var p = e.mc().player;
            if (p.input.hasForwardImpulse() && !p.isShiftKeyDown() && !p.horizontalCollision
                    && p.getFoodData().getFoodLevel() > 6) p.setSprinting(true);
        });
    }
}
