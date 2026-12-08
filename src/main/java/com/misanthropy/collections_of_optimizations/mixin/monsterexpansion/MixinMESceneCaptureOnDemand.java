package com.misanthropy.collections_of_optimizations.mixin.monsterexpansion;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.saksolm.monsterexpansion.client.DistortionFboManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DistortionFboManager.class, remap = false)
public abstract class MixinMESceneCaptureOnDemand {

    @Unique
    private static final long COO$KEEP_CAPTURING_NANOS = 2_000_000_000L;

    @Unique
    private static volatile long coo$lastSceneRequest = Long.MIN_VALUE / 2;

    @Unique
    private static volatile long coo$lastSceneWithEntitiesRequest = Long.MIN_VALUE / 2;

    @Inject(method = "captureScene", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$captureSceneOnDemand(CallbackInfo ci) {
        if (CoOConfig.monsterexpansionCaptureSceneOnDemand && System.nanoTime() - coo$lastSceneRequest > COO$KEEP_CAPTURING_NANOS) {
            ci.cancel();
        }
    }

    @Inject(method = "captureSceneAfterEntities", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$captureSceneAfterEntitiesOnDemand(CallbackInfo ci) {
        if (CoOConfig.monsterexpansionCaptureSceneOnDemand && System.nanoTime() - coo$lastSceneWithEntitiesRequest > COO$KEEP_CAPTURING_NANOS) {
            ci.cancel();
        }
    }

    @Inject(method = "getSceneTextureId", at = @At("HEAD"), require = 0)
    private static void coo$noteSceneRequest(CallbackInfoReturnable<Integer> cir) {
        coo$lastSceneRequest = System.nanoTime();
    }

    @Inject(method = "getSceneWithEntitiesTextureId", at = @At("HEAD"), require = 0)
    private static void coo$noteSceneWithEntitiesRequest(CallbackInfoReturnable<Integer> cir) {
        coo$lastSceneWithEntitiesRequest = System.nanoTime();
    }
}
