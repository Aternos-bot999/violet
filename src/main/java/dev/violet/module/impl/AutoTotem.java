package dev.violet.module.impl;

import dev.violet.event.TickEvent;
import dev.violet.module.*;
import dev.violet.module.Module;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;

/** Keeps a totem in the offhand. */
public class AutoTotem extends Module {
    public AutoTotem() {
        super("Auto totem", Category.PLAYER);
        listen(TickEvent.class, e -> {
            var p = e.mc().player;
            if (p.containerMenu != p.inventoryMenu || p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
            for (int i = 0; i < 36; i++) {
                if (!p.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) continue;
                int slot = i < 9 ? i + 36 : i; // hotbar slots are numbered differently in the menu
                e.mc().gameMode.handleContainerInput(p.inventoryMenu.containerId, slot, 40, ContainerInput.SWAP, p);
                return;
            }
        });
    }
}
