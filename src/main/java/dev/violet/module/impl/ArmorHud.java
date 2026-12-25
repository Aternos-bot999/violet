package dev.violet.module.impl;

import dev.violet.module.HudModule;
import dev.violet.setting.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorHud extends HudModule {
    private final Setting.Mode format = add(new Setting.Mode("Format", "Percent", "Points"));

    public ArmorHud() { super("Armor", 4, 36); }

    @Override public void draw(GuiGraphicsExtractor ctx) {
        width = 66; height = 72;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            ItemStack stack = mc.player.getItemBySlot(slots[i]);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            int left = stack.getMaxDamage() - stack.getDamageValue();
            int pct = left * 100 / stack.getMaxDamage();
            String s = format.get().equals("Percent") ? pct + "%" : String.valueOf(left);
            ctx.item(stack, x, y + i * 18);
            ctx.text(mc.font, s, x + 20, y + i * 18 + 4, pct < 20 ? 0xFFFF5555 : 0xFFEDEDED);
        }
    }
}
