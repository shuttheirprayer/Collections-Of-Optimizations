package com.misanthropy.collections_of_optimizations.mixin.l2complements;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EnchantmentNames;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "dev.xkmc.l2complements.events.EnchUtils", remap = false)
public abstract class MixinL2CEnchantmentLookup {

    @WrapOperation(
            method = "getTagEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/item/ItemStack;)I",
            at = @At(value = "INVOKE", target = "Ldev/xkmc/l2complements/events/EnchUtils;getEnchantmentId(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/resources/ResourceLocation;"),
            remap = false,
            require = 0
    )
    private static ResourceLocation coo$compareName(CompoundTag entry, Operation<ResourceLocation> original,
                                                    @Local(ordinal = 0) ResourceLocation wanted) {
        if (!CoOConfig.l2complementsLeanEnchantmentLookup || wanted == null || wanted.getClass() != ResourceLocation.class) {
            return original.call(entry);
        }
        return EnchantmentNames.matches(entry.getString("id"), wanted.getNamespace(), wanted.getPath()) ? wanted : null;
    }
}
