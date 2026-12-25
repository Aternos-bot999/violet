package dev.violet.module.impl;

import dev.violet.Violet;
import dev.violet.gui.Theme;
import dev.violet.module.HudModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.Comparator;

/** Gradient list of enabled modules. */
public class ModuleListHud extends HudModule {
    public ModuleListHud() { super("Module list", 4, 116); }

    @Override public void draw(GuiGraphicsExtractor ctx) {
        var active = Violet.MODULES.all().stream().filter(m -> m.isEnabled() && !(m instanceof HudModule))
            .sorted(Comparator.comparingInt(m -> -mc.font.width(m.name))).toList();
        width = 70; height = Math.max(12, active.size() * 11);
        int row = 0;
        for (var m : active) {
            int w = mc.font.width(m.name) + 8, ry = y + row * 11;
            ctx.fill(x, ry, x + w, ry + 11, 0x90101014);
            ctx.fill(x, ry, x + 2, ry + 11, Theme.accent(row));
            ctx.text(mc.font, m.name, x + 5, ry + 2, Theme.accent(row));
            width = Math.max(width, w);
            row++;
        }
    }
}
