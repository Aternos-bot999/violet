package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.gui.Notify;
import dev.violet.module.*;
import dev.violet.module.Module;
import dev.violet.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

/** Warns once when a worn elytra is close to breaking. */
public class ElytraWarning extends Module {
    private final Setting.Slider limit = add(new Setting.Slider("Durability", 40, 5, 200, 5));
    private boolean warned;

    public ElytraWarning() {
        super("Elytra warning", Category.MISC);
        listen(TickEvent.class, e -> {
            var chest = e.mc().player.getItemBySlot(EquipmentSlot.CHEST);
            boolean low = chest.is(Items.ELYTRA) && chest.getMaxDamage() - chest.getDamageValue() < limit.value;
            if (low && !warned) Notify.show(Component.literal("Elytra is almost broken, land soon!"));
            warned = low;
        });
    }
}
