package dev.violet.gui;

import dev.violet.Violet;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import net.minecraft.network.chat.Component;
import java.util.*;

/** One window: category sidebar, module cards with switches, settings under each card. */
public class ClickGui extends Screen {
    private static final int SIDE = 84, ROW = 24, SUB = 18, HEAD = 30;
    private static Category tab = Category.RENDER;
    private static final Set<Module> EXPANDED = new HashSet<>();
    private final Map<Module, Float> switches = new HashMap<>();
    private final long opened = System.currentTimeMillis();
    private int wx, wy, ww, wh;
    private float scroll, indicator = -1;
    private Setting.Slider sliding;
    private Module binding;

    public ClickGui() { super(Component.literal("Violet")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void extractBackground(GuiGraphicsExtractor c, int mx, int my, float delta) {
        c.fillGradient(0, 0, width, height, 0x90080010, 0xB0200830);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor c, int mx, int my, float delta) {
        ww = Math.min(380, width - 20); wh = Math.min(240, height - 20);
        float t = Math.min(1, (System.currentTimeMillis() - opened) / 250f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        wx = (width - ww) / 2; wy = (height - wh) / 2 + (int) ((1 - ease) * 30);

        for (int i = 6; i > 0; i--) // soft glow
            Draw.rounded(c, wx - i, wy - i, ww + i * 2, wh + i * 2, 8 + i, Theme.alpha(Theme.accent(0), 10));
        Draw.rounded(c, wx, wy, ww, wh, 8, 0xF4101014);
        for (int x = 8; x < ww - 8; x += 4)
            c.fill(wx + x, wy, wx + Math.min(x + 4, ww - 8), wy + 2, Theme.accent(x / 16));
        c.text(font, "VIOLET", wx + 12, wy + 12, Theme.accent(0));
        c.text(font, tab.name(), wx + SIDE + 10, wy + 12, 0xFFEDEDED);

        float target = wy + HEAD + tab.ordinal() * ROW;
        indicator = indicator < 0 ? target : indicator + (target - indicator) * 0.3f;
        Draw.rounded(c, wx + 6, (int) indicator, SIDE - 12, ROW - 4, 5, Theme.alpha(Theme.accent(0), 70));
        for (Category cat : Category.values())
            c.text(font, cat.name(), wx + 14, wy + HEAD + cat.ordinal() * ROW + 6, cat == tab ? 0xFFFFFFFF : 0xFF8A8A96);

        c.enableScissor(wx + SIDE, wy + HEAD, wx + ww, wy + wh - 6);
        int x = wx + SIDE + 6, w = ww - SIDE - 12, y = wy + HEAD - (int) scroll;
        for (Module m : Violet.MODULES.in(tab)) {
            boolean hover = in(mx, my, x, y, w, ROW - 3);
            float on = switches.getOrDefault(m, m.isEnabled() ? 1f : 0f);
            on += ((m.isEnabled() ? 1 : 0) - on) * 0.25f;
            switches.put(m, on);
            Draw.rounded(c, x, y, w, ROW - 3, 5, hover ? 0xFF25252F : 0xFF1A1A21);
            c.fill(x, y + 5, x + 2, y + ROW - 8, Theme.alpha(Theme.accent(y / 8), (int) (on * 255)));
            c.text(font, m.name, x + 9, y + 7, Theme.mix(0xFF9A9AA6, 0xFFFFFFFF, on));
            String bind = m == binding ? "press a key..." : m.key > 0
                ? "[" + InputConstants.Type.KEYSYM.getOrCreate(m.key).getDisplayName().getString() + "]" : "";
            c.text(font, bind, x + w - 36 - font.width(bind), y + 7, 0xFF707080);
            Draw.rounded(c, x + w - 30, y + 5, 22, 11, 5, Theme.mix(0xFF34343F, Theme.accent(y / 8), on));
            Draw.rounded(c, x + w - 28 + (int) (on * 11), y + 7, 7, 7, 3, 0xFFFFFFFF);
            y += ROW;
            if (!EXPANDED.contains(m)) continue;
            for (Setting s : m.settings) { setting(c, s, x + 8, y, w - 16); y += SUB; }
        }
        c.disableScissor();
    }

    private void setting(GuiGraphicsExtractor c, Setting s, int x, int y, int w) {
        String value = switch (s) {
            case Setting.Bool b -> b.value ? "ON" : "OFF";
            case Setting.Mode m -> m.get();
            case Setting.Slider sl -> String.valueOf(Math.round(sl.value * 10) / 10.0);
        };
        c.text(font, s.name, x, y + 3, 0xFFB0B0BC);
        c.text(font, value, x + w - font.width(value), y + 3, Theme.accent(y / 8));
        if (s instanceof Setting.Slider sl) {
            int fill = (int) (w * (sl.value - sl.min) / (sl.max - sl.min));
            c.fill(x, y + 13, x + w, y + 15, 0xFF2C2C36);
            c.fill(x, y + 13, x + fill, y + 15, Theme.accent(y / 8));
        }
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override public boolean mouseClicked(MouseButtonEvent ev, boolean twice) {
        double mx = ev.x(), my = ev.y();
        for (Category cat : Category.values())
            if (in(mx, my, wx, wy + HEAD + cat.ordinal() * ROW, SIDE, ROW)) { tab = cat; scroll = 0; return true; }
        if (!in(mx, my, wx + SIDE, wy + HEAD, ww - SIDE, wh - HEAD - 6)) return super.mouseClicked(ev, twice);

        int x = wx + SIDE + 6, w = ww - SIDE - 12, y = wy + HEAD - (int) scroll;
        for (Module m : Violet.MODULES.in(tab)) {
            if (in(mx, my, x, y, w, ROW)) {
                if (ev.button() == 0) m.toggle();
                else if (ev.button() == 2) binding = m;
                else if (ev.button() == 1 && !EXPANDED.remove(m)) EXPANDED.add(m);
                return true;
            }
            y += ROW;
            if (!EXPANDED.contains(m)) continue;
            for (Setting s : m.settings) {
                if (in(mx, my, x, y, w, SUB)) {
                    switch (s) {
                        case Setting.Bool b -> b.value = !b.value;
                        case Setting.Mode mode -> mode.next();
                        case Setting.Slider sl -> { sliding = sl; slide(mx); }
                    }
                    return true;
                }
                y += SUB;
            }
        }
        return true;
    }

    @Override public boolean keyPressed(KeyEvent ev) {
        if (binding == null) return super.keyPressed(ev);
        // Escape or Delete removes the hotkey
        binding.key = ev.key() == GLFW.GLFW_KEY_ESCAPE || ev.key() == GLFW.GLFW_KEY_DELETE ? -1 : ev.key();
        binding = null;
        Keys.save();
        return true;
    }

    private void slide(double mx) { sliding.set((mx - (wx + SIDE + 14)) / (ww - SIDE - 28)); }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int total = 0;
        for (Module m : Violet.MODULES.in(tab)) total += ROW + (EXPANDED.contains(m) ? m.settings.size() * SUB : 0);
        scroll = Math.clamp(scroll - (float) sy * 16, 0f, (float) Math.max(0, total - (wh - HEAD - 6)));
        return true;
    }

    @Override public boolean mouseDragged(MouseButtonEvent ev, double dx, double dy) {
        if (sliding != null) slide(ev.x());
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent ev) { sliding = null; return true; }
}
