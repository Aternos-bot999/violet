package dev.violet.module;

import dev.violet.event.HudEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A draggable HUD element. Subclasses draw at (x, y) and set width/height. */
public abstract class HudModule extends Module {
    public int x, y, width = 40, height = 12;
    protected final Minecraft mc = Minecraft.getInstance();

    protected HudModule(String name, int x, int y) {
        super(name, Category.HUD);
        this.x = x; this.y = y;
        listen(HudEvent.class, e -> {
            if (mc.player != null
                    && !(mc.gui.screen() instanceof dev.violet.gui.HudEditor)) draw(e.ctx());
        });
    }

    public abstract void draw(GuiGraphicsExtractor ctx);

    protected void text(GuiGraphicsExtractor ctx, String s) {
        width = mc.font.width(s) + 8; height = 13;
        ctx.fill(x, y, x + width, y + height, 0xA0141414);
        ctx.fill(x, y, x + 1, y + height, 0xFF8A2BE2);
        ctx.text(mc.font, s, x + 5, y + 3, 0xFFEDEDED);
    }
}
