package dev.violet.mixin;

import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Writes an option value directly, skipping the slider's 30-110 check. */
@Mixin(OptionInstance.class)
public interface OptionAccessor {
    @Accessor("value")
    void violet$setValue(Object value);
}
