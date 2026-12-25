package dev.violet.gui;

import dev.violet.Violet;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;

public class ClickGui extends Screen {
    private static final int W = 112, ROW = 16;
    private static final int BG = 0xF0141414, HOVER = 0xFF242424, ACCENT = 0xFF8A2BE2,
                             TEXT = 0xFFEDEDED, MUTED = 0xFF909090;

    private static final class Panel {
        final Category category; int x, y = 24; boolean open = true;
        Panel(Category c, int x) { category = c; this.x = x; }
    }

    // static: positions and expanded state survive closing the menu
    private static final List<Panel> PANELS = new ArrayList<>();
    private static final Set<Module> EXPANDED = new HashSet<>();
    static {
        for (Category c : Category.values()) PANELS.add(new Panel(c, 8 + c.ordinal() * (W + 6)));
    }

    private Panel dragging;
    private Setting.Slider sliding;
    private int dragX, dragY, slideX;

    public ClickGui() { super(Component.literal("Violet")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void extractBackground(GuiGraphicsExtractor c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x60000000); // dim instead of vanilla blur
    }

    @Override public void extractRenderState(GuiGraphicsExtractor c, int mx, int my, float delta) {
        super.extractRenderState(c, mx, my, delta);
        for (Panel p : PANELS) {
            Draw.rounded(c, p.x, p.y, W, panelHeight(p), 5, BG);
            String title = p.category.name().charAt(0) + p.category.name().substring(1).toLowerCase();
            if (p.category == Category.HUD) title = "HUD";
            c.text(font, title, p.x + 7, p.y + 5, TEXT);
            c.fill(p.x + 6, p.y + ROW - 1, p.x + W - 6, p.y + ROW, ACCENT);
            if (!p.open) continue;

            int y = p.y + ROW + 2;
            for (Module m : Violet.MODULES.in(p.category)) {
                if (inside(mx, my, p.x, y)) c.fill(p.x + 2, y, p.x + W - 2, y + ROW, HOVER);
                if (m.isEnabled()) c.fill(p.x + 2, y + 2, p.x + 4, y + ROW - 2, ACCENT);
                c.text(font, m.name, p.x + 8, y + 4, m.isEnabled() ? TEXT : MUTED);
                y += ROW;
                if (!EXPANDED.contains(m)) continue;
                for (Setting s : m.settings) { drawSetting(c, s, p.x, y); y += ROW; }
            }
        }
    }

    private void drawSetting(GuiGraphicsExtractor c, Setting s, int x, int y) {
        String label = switch (s) {
            case Setting.Bool b -> b.name + ": " + (b.value ? "on" : "off");
            case Setting.Mode m -> m.name + ": " + m.get();
            case Setting.Slider sl -> sl.name + ": " + (float) sl.value;
        };
        if (s instanceof Setting.Slider sl) {
            int fill = (int) ((W - 20) * (sl.value - sl.min) / (sl.max - sl.min));
            c.fill(x + 10, y + 13, x + W - 10, y + 15, HOVER);
            c.fill(x + 10, y + 13, x + 10 + fill, y + 15, ACCENT);
        }
        c.text(font, label, x + 10, y + 3, MUTED);
    }

    private int panelHeight(Panel p) {
        int rows = 1;
        if (p.open) for (Module m : Violet.MODULES.in(p.category))
            rows += 1 + (EXPANDED.contains(m) ? m.settings.size() : 0);
        return rows * ROW + 5;
    }

    private boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + W && my >= y && my < y + ROW;
    }

    @Override public boolean mouseClicked(MouseButtonEvent ev, boolean twice) {
        double mx = ev.x(), my = ev.y(); int button = ev.button();
        // reverse order: the panel drawn on top gets the click
        for (int i = PANELS.size() - 1; i >= 0; i--) {
            Panel p = PANELS.get(i);
            if (inside(mx, my, p.x, p.y)) {
                if (button == 1) p.open = !p.open;
                else { dragging = p; dragX = (int) mx - p.x; dragY = (int) my - p.y; }
                PANELS.add(PANELS.remove(i));
                return true;
            }
            if (!p.open) continue;
            int y = p.y + ROW + 2;
            for (Module m : Violet.MODULES.in(p.category)) {
                if (inside(mx, my, p.x, y)) {
                    if (button == 0) m.toggle();
                    else if (button == 1 && !EXPANDED.remove(m)) EXPANDED.add(m);
                    return true;
                }
                y += ROW;
                if (!EXPANDED.contains(m)) continue;
                for (Setting s : m.settings) {
                    if (inside(mx, my, p.x, y)) {
                        switch (s) {
                            case Setting.Bool b -> b.value = !b.value;
                            case Setting.Mode mode -> mode.next();
                            case Setting.Slider sl -> { sliding = sl; slideX = p.x + 10; slide(mx); }
                        }
                        return true;
                    }
                    y += ROW;
                }
            }
        }
        return super.mouseClicked(ev, twice);
    }

    private void slide(double mx) { sliding.set((mx - slideX) / (W - 20)); }

    @Override public boolean mouseDragged(MouseButtonEvent ev, double dx, double dy) {
        double mx = ev.x(), my = ev.y();
        if (sliding != null) slide(mx);
        if (dragging != null) {
            dragging.x = Math.clamp((int) mx - dragX, 0, Math.max(0, width - W));
            dragging.y = Math.clamp((int) my - dragY, 0, Math.max(0, height - ROW));
        }
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent ev) {
        dragging = null; sliding = null;
        return true;
    }
}
