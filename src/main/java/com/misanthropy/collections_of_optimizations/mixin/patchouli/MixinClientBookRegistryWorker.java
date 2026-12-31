package com.misanthropy.collections_of_optimizations.mixin.patchouli;

import com.misanthropy.collections_of_optimizations.core.PatchouliBookWorker;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.client.book.ClientBookRegistry;

@Mixin(value = ClientBookRegistry.class, remap = false)
public abstract class MixinClientBookRegistryWorker {

    @Inject(method = "reload", at = @At("HEAD"), require = 0)
    private void coo$otherReloadWins(CallbackInfo ci) {
        PatchouliBookWorker.cancel();
    }

    @Inject(method = "displayBookGui", at = @At("HEAD"), require = 0)
    private void coo$finishBeforeOpening(ResourceLocation book, ResourceLocation entry, int page, CallbackInfo ci) {
        PatchouliBookWorker.finishNow();
    }
}
