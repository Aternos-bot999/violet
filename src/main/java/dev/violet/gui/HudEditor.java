package dev.violet.gui;

import dev.violet.Violet;
import dev.violet.module.HudModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag enabled HUD elements with the left mouse button. */
public class HudEditor extends Screen {
    private HudModule held;
    private int offX, offY;

    public HudEditor() { super(Component.literal("HUD editor")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void extractBackground(GuiGraphicsExtractor c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor c, int mx, int my, float delta) {
        super.extractRenderState(c, mx, my, delta);
        c.centeredText(font, "Drag elements. Press Esc when done.", width / 2, height / 2, 0xFFEDEDED);
        for (var m : Violet.MODULES.all()) {
            if (m instanceof HudModule h && h.isEnabled()) {
                h.draw(c);
                c.fill(h.x - 1, h.y - 1, h.x + h.width + 1, h.y, 0xFF8A2BE2);
                c.fill(h.x - 1, h.y + h.height, h.x + h.width + 1, h.y + h.height + 1, 0xFF8A2BE2);
            }
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent ev, boolean twice) {
        double mx = ev.x(), my = ev.y(); int button = ev.button();
        for (var m : Violet.MODULES.all()) {
            if (button == 0 && m instanceof HudModule h && h.isEnabled()
                    && mx >= h.x && mx < h.x + h.width && my >= h.y && my < h.y + h.height) {
                held = h; offX = (int) mx - h.x; offY = (int) my - h.y;
            }
        }
        return true;
    }

    @Override public boolean mouseDragged(MouseButtonEvent ev, double dx, double dy) {
        double mx = ev.x(), my = ev.y();
        if (held != null) {
            held.x = Math.clamp((int) mx - offX, 0, Math.max(0, width - held.width));
            held.y = Math.clamp((int) my - offY, 0, Math.max(0, height - held.height));
        }
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent ev) { held = null; return true; }
}
