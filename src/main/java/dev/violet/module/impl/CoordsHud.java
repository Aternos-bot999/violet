package dev.violet.module.impl;

import dev.violet.module.HudModule;
import dev.violet.setting.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class CoordsHud extends HudModule {
    private final Setting.Slider decimals = add(new Setting.Slider("Decimals", 0, 0, 2, 1));
    private final Setting.Bool nether = add(new Setting.Bool("Show converted", true));

    public CoordsHud() { super("Coordinates", 4, 20); }

    @Override public void draw(GuiGraphicsExtractor ctx) {
        var p = mc.player;
        String f = "%." + (int) decimals.value + "f";
        String s = String.format("XYZ " + f + " " + f + " " + f, p.getX(), p.getY(), p.getZ());
        if (nether.value) {
            boolean inNether = p.level().dimension() == net.minecraft.world.level.Level.NETHER;
            double k = inNether ? 8 : 0.125;
            if (p.level().dimension() != net.minecraft.world.level.Level.END)
                s += String.format("  (%s %.0f %.0f)", inNether ? "OW" : "Nether", p.getX() * k, p.getZ() * k);
        }
        text(ctx, s);
    }
}
