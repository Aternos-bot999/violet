package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Logs chunks with many storage blocks to violet-bases.txt. */
public class BaseFinder extends Module {
    private final Setting.Slider minimum = add(new Setting.Slider("Min storage", 8, 2, 40, 1));
    private final Set<String> seen = new HashSet<>();
    private int ticks;

    public BaseFinder() {
        super("Base finder", Category.MISC);
        listen(TickEvent.class, e -> { if (++ticks % 40 == 0) scan(e.mc()); });
    }

    private void scan(Minecraft mc) {
        for (var chunk : Storage.chunks(mc)) {
            long count = chunk.getBlockEntities().values().stream().filter(Storage::is).count();
            if (count < minimum.value) continue;
            var pos = chunk.getPos();
            String server = mc.getCurrentServer() == null ? "singleplayer" : mc.getCurrentServer().ip;
            String dim = mc.level.dimension().identifier().getPath();
            if (!seen.add(server + dim + pos)) continue;
            String line = server + " " + dim + " X=" + pos.getMiddleBlockX() + " Z=" + pos.getMiddleBlockZ() + " storage=" + count;
            mc.player.sendSystemMessage(Component.literal("[Violet] " + line));
            try {
                Files.writeString(FabricLoader.getInstance().getGameDir().resolve("violet-bases.txt"),
                    line + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException ex) {
                mc.player.sendSystemMessage(Component.literal("[Violet] Could not save: " + ex.getMessage()));
            }
        }
    }
}
