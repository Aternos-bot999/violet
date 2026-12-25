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

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, code, category));
    }

    private static void enable(Class<?> type) {
        for (var m : MODULES.all())
            if (type.isInstance(m) && !m.isEnabled()) m.toggle();
    }

    @Override
    public void onInitializeClient() {
        MODULES.init();
        dev.violet.module.Keys.load();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("violet", "main"));
        KeyMapping macro = key("key.violet.macro", GLFW.GLFW_KEY_H, category);
        KeyMapping panic = key("key.violet.panic", GLFW.GLFW_KEY_END, category);
        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.violet.open",
            GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.gui.setScreen(new ClickGui());
            while (macro.consumeClick()) enable(dev.violet.module.impl.ChatMacro.class);
            while (panic.consumeClick()) enable(dev.violet.module.impl.Panic.class);
            if (mc.player != null) dev.violet.module.Keys.tick(mc);
            if (mc.player != null) BUS.post(new TickEvent(mc));
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("violet", "hud"),
            (graphics, delta) -> {
                BUS.post(new HudEvent(graphics));
                dev.violet.gui.Notify.render(graphics);
            });
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> BUS.post(new WorldEvent()));
    }
}
