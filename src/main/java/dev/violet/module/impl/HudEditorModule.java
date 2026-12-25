package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.gui.HudEditor;
import dev.violet.module.*;
import dev.violet.module.Module;

/** Toggle it on, close the menu, and the editor opens. */
public class HudEditorModule extends Module {
    public HudEditorModule() {
        super("Edit HUD", Category.MISC);
        listen(TickEvent.class, e -> {
            if (e.mc().gui.screen() == null) { toggle(); e.mc().gui.setScreen(new HudEditor()); }
        });
    }
}
