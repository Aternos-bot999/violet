package dev.violet.module.impl;

import dev.violet.Violet;
import dev.violet.module.*;
import dev.violet.module.Module;

/** Turns every module off (HUD elements stay). Also on the End key. */
public class Panic extends Module {
    public Panic() { super("Panic", Category.MISC); }

    @Override protected void onEnable() {
        for (var m : Violet.MODULES.all())
            if (m != this && m.isEnabled() && !(m instanceof HudModule)) m.toggle();
        toggle();
    }
}
