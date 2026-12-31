package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;

@Mixin(AttributeMap.class)
public abstract class MixinAttributeMapFastLookup {

    @Shadow
    @Final
    private Map<Attribute, AttributeInstance> attributes;

    @Shadow
    @Final
    private AttributeSupplier supplier;

    @WrapMethod(method = "getInstance(Lnet/minecraft/world/entity/ai/attributes/Attribute;)Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;", require = 0)
    private AttributeInstance coo$answerWithoutCompute(Attribute attribute, Operation<AttributeInstance> original) {
        if (CoOConfig.vanillaFastAttributeInstanceLookup) {
            AttributeInstance existing = this.attributes.get(attribute);
            if (existing != null || !this.supplier.hasAttribute(attribute)) {
                return existing;
            }
        }
        return original.call(attribute);
    }
}
