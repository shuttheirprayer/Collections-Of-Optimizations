package com.misanthropy.collections_of_optimizations.mixin.musketmod;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "ewewukek.musketmod.GunItem", remap = false)
public abstract class MixinGunItemTagCreation {

    @Inject(method = "isLoaded(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$untaggedIsNotLoaded(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getTag() == null) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getLoadingStage(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$untaggedHasNoLoadingStage(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack.getTag() == null) {
            cir.setReturnValue(0);
        }
    }
}
