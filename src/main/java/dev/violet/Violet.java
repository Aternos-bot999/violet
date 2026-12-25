package dev.violet;

import dev.violet.event.*;
import dev.violet.gui.ClickGui;
import dev.violet.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Violet implements ClientModInitializer {
    public static final EventBus BUS = new EventBus();
    public static final ModuleManager MODULES = new ModuleManager();

    @Override
    public void onInitializeClient() {
        MODULES.init();
        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.violet.open",
            GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.register(Identifier.fromNamespaceAndPath("violet", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.gui.setScreen(new ClickGui());
            if (mc.player != null) BUS.post(new TickEvent(mc));
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("violet", "hud"),
            (graphics, delta) -> BUS.post(new HudEvent(graphics)));
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> BUS.post(new WorldEvent()));
    }
}
