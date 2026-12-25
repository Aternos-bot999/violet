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

/** Click the module to send one line of violet-macros.txt; it then turns itself off. */
public class ChatMacro extends Module {
    private final Setting.Slider line = add(new Setting.Slider("Line", 1, 1, 10, 1));

    public ChatMacro() {
        super("Chat macro", Category.MISC);
        listen(TickEvent.class, e -> { send(e.mc()); toggle(); });
    }

    private void send(Minecraft mc) {
        var file = FabricLoader.getInstance().getGameDir().resolve("violet-macros.txt");
        try {
            if (Files.notExists(file)) Files.write(file, List.of("gg", "/spawn", "/home"));
            var lines = Files.readAllLines(file);
            int i = (int) line.value - 1;
            if (i >= lines.size() || lines.get(i).isBlank()) {
                mc.player.sendSystemMessage(Component.literal("[Violet] Line " + (i + 1) + " is empty in " + file));
                return;
            }
            String text = lines.get(i);
            if (text.startsWith("/")) mc.player.connection.sendCommand(text.substring(1));
            else mc.player.connection.sendChat(text);
            mc.player.sendSystemMessage(Component.literal("[Violet] Sent: " + text));
        } catch (IOException ex) {
            mc.player.sendSystemMessage(Component.literal("[Violet] Macro file error: " + ex.getMessage()));
        }
    }
}
