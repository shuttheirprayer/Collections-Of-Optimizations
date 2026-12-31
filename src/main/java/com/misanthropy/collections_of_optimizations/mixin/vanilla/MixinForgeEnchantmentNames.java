package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EnchantmentNames;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public abstract class MixinForgeEnchantmentNames {

    @WrapOperation(
            method = "getTagEnchantmentLevel",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantmentId(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/resources/ResourceLocation;", remap = true),
            remap = false,
            require = 0
    )
    private static ResourceLocation coo$compareName(CompoundTag entry, Operation<ResourceLocation> original,
                                                    @Local(ordinal = 0) ResourceLocation wanted) {
        if (!CoOConfig.forgeCompareEnchantmentIds || wanted == null || wanted.getClass() != ResourceLocation.class) {
            return original.call(entry);
        }
        return EnchantmentNames.matches(entry.getString("id"), wanted.getNamespace(), wanted.getPath()) ? wanted : null;
    }
}
