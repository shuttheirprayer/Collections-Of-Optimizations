package com.misanthropy.collections_of_optimizations.mixin.somakespells;

import com.misanthropy.collections_of_optimizations.core.AttributeBaseline;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

import java.util.List;

@Mixin(value = {ItemAttributeModifierEvent.class, CurioAttributeModifierEvent.class}, remap = false)
public abstract class MixinAttributeBaseline implements AttributeBaseline {
    @Unique
    private List<?> coo$baseline;

    @Override
    public List<?> coo$exchangeBaseline(List<?> replacement) {
        List<?> previous = coo$baseline;
        coo$baseline = replacement;
        return previous;
    }
}
