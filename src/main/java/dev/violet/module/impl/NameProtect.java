package dev.violet.module.impl;

import dev.violet.event.*;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

/** Replaces your name in server messages, for screenshots and streams. */
public class NameProtect extends Module {
    public NameProtect() {
        super("Name protect", Category.MISC);
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            var player = Minecraft.getInstance().player;
            if (!isEnabled() || player == null) return message;
            String name = player.getName().getString(), text = message.getString();
            return text.contains(name) ? Component.literal(text.replace(name, "Player")) : message;
        });
    }
}
