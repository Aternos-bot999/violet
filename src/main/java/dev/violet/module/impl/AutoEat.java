package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.gui.Notify;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;

/** Eats food from the hotbar when hunger drops. */
public class AutoEat extends Module {
    private final Setting.Slider hunger = add(new Setting.Slider("Eat below", 14, 2, 19, 1));
    private int previous = -1;

    public AutoEat() {
        super("Auto eat", Category.PLAYER);
        listen(TickEvent.class, e -> {
            var mc = e.mc();
            var me = mc.player;
            boolean hungry = me.getFoodData().getFoodLevel() < (previous < 0 ? hunger.value : 20);
            if (!hungry || mc.gui.screen() != null) { stop(mc); return; }
            for (int i = 0; i < 9; i++) {
                if (!me.getInventory().getItem(i).has(DataComponents.FOOD)) continue;
                if (previous < 0) previous = me.getInventory().getSelectedSlot();
                me.getInventory().setSelectedSlot(i);
                mc.options.keyUse.setDown(true);
                return;
            }
            stop(mc);
        });
    }

    private void stop(Minecraft mc) {
        if (previous < 0) return;
        mc.options.keyUse.setDown(false);
        if (mc.player != null) mc.player.getInventory().setSelectedSlot(previous);
        previous = -1;
    }

    @Override protected void onDisable() { stop(Minecraft.getInstance()); }
}
