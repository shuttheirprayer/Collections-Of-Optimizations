package com.misanthropy.collections_of_optimizations.mixin.tomsstorage;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.tom.storagemod.tile.BasicInventoryHopperBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BasicInventoryHopperBlockEntity.class, remap = false)
public abstract class MixinBasicHopperBlockedRest {

    @Shadow
    private int cooldown;

    @ModifyExpressionValue(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/items/ItemHandlerHelper;insertItemStacked(Lnet/minecraftforge/items/IItemHandler;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;",
                    ordinal = 0
            ),
            require = 0
    )
    private ItemStack coo$restWhenBlocked(ItemStack leftover) {
        if (CoOConfig.tomsstorageRestBlockedHoppers && !leftover.isEmpty()) {
            this.cooldown = 10;
        }
        return leftover;
    }
}
