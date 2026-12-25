package dev.violet.module.impl;

import dev.violet.module.HudModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class FpsHud extends HudModule {
    public FpsHud() { super("FPS", 4, 4); }
    @Override public void draw(GuiGraphicsExtractor ctx) { text(ctx, mc.getFps() + " FPS"); }
}
