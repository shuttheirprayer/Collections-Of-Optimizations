package com.misanthropy.collections_of_optimizations.mixin.yacl;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import dev.isxander.yacl3.gui.image.YACLImageReloadListener;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Mixin(YACLImageReloadListener.class)
public abstract class MixinYaclLazyImages {

    @Inject(method = "reload", at = @At("HEAD"), cancellable = true, require = 0)
    private void coo$decodeOnFirstUse(PreparableReloadListener.PreparationBarrier barrier, ResourceManager manager, ProfilerFiller prepareProfiler, ProfilerFiller applyProfiler,
                                      Executor background, Executor game, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        if (CoOConfig.yaclLazyImages) {
            cir.setReturnValue(barrier.wait(null));
        }
    }
}
