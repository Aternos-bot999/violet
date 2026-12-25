package dev.violet.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import java.util.*;

/** Achievement-style popups in the top right corner. */
public final class Notify {
    private record Note(String text, long created) {}
    private static final List<Note> notes = new ArrayList<>();
    private static final long LIFE = 5000, SLIDE = 250;

    public static void show(Component message) {
        notes.add(new Note(message.getString().replace("[Violet] ", ""), System.currentTimeMillis()));
        if (notes.size() > 5) notes.remove(0);
    }

    public static void render(GuiGraphicsExtractor c) {
        var mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        notes.removeIf(n -> now - n.created() > LIFE);
        int y = 6;
        for (Note n : notes) {
            long age = now - n.created();
            float shown = Math.min(1, Math.min(age, LIFE - age) / (float) SLIDE);
            var lines = mc.font.getSplitter().splitLines(n.text(), 220, net.minecraft.network.chat.Style.EMPTY);
            int w = 70, h = 18 + lines.size() * 10;
            for (var line : lines) w = Math.max(w, mc.font.width(line.getString()) + 16);
            int x = c.guiWidth() - (int) ((w + 6) * shown);
            Draw.rounded(c, x, y, w, h, 5, 0xF0101014);
            c.fill(x, y + 5, x + 2, y + h - 5, Theme.accent(0));
            c.text(mc.font, "VIOLET", x + 8, y + 5, Theme.accent(0));
            for (int i = 0; i < lines.size(); i++)
                c.text(mc.font, lines.get(i).getString(), x + 8, y + 16 + i * 10, 0xFFEDEDED);
            y += h + 4;
        }
    }
}
