package com.misanthropy.collections_of_optimizations.mixin.geckolib;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.misanthropy.collections_of_optimizations.core.SpreadEntityTicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

@Mixin(value = GeoModel.class, remap = false)
public abstract class MixinGeoModelSpreadFrameTime {

    @ModifyExpressionValue(
            method = "handleAnimations",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getFrameTime()F"),
            remap = true,
            require = 0
    )
    private float coo$heldFrameTime(float frameTime, @Local(argsOnly = true) GeoAnimatable animatable) {
        return animatable instanceof SpreadEntityTicks.Pending pending && pending.coo$spreadPending() ? 1.0F : frameTime;
    }
}
