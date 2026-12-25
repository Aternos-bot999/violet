package dev.violet.module;

import com.mojang.blaze3d.platform.InputConstants;
import dev.violet.Violet;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Per-module hotkeys, saved to violet-keys.txt as name=keycode. */
public final class Keys {
    private static final Set<Module> held = new HashSet<>();

    private static Path file() { return FabricLoader.getInstance().getGameDir().resolve("violet-keys.txt"); }

    public static void load() {
        try {
            if (Files.notExists(file())) return;
            for (String line : Files.readAllLines(file())) {
                String[] parts = line.split("=");
                for (var m : Violet.MODULES.all())
                    if (parts.length == 2 && m.name.equals(parts[0])) m.key = Integer.parseInt(parts[1].trim());
            }
        } catch (IOException | NumberFormatException ignored) {
            // a broken file only means no hotkeys
        }
    }

    public static void save() {
        try {
            Files.write(file(), Violet.MODULES.all().stream().filter(m -> m.key > 0)
                .map(m -> m.name + "=" + m.key).toList());
        } catch (IOException ignored) {
            // hotkeys still work until the game closes
        }
    }

    /** Toggle on key press, only while no menu or chat is open. */
    public static void tick(Minecraft mc) {
        for (var m : Violet.MODULES.all()) {
            if (m.key <= 0) continue;
            boolean down = InputConstants.isKeyDown(mc.getWindow(), m.key);
            if (!down) held.remove(m);
            else if (held.add(m) && mc.gui.screen() == null) m.toggle();
        }
    }
}
