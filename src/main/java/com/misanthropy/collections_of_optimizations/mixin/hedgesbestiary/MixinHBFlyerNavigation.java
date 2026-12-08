package com.misanthropy.collections_of_optimizations.mixin.hedgesbestiary;

import com.hedge.hedges_bestiary.entity.types.TamableFlyer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.hedge.hedges_bestiary.entity.types.TamableFlyer", remap = false)
public abstract class MixinHBFlyerNavigation {

    @WrapOperation(
            method = "tickFlight",
            at = @At(value = "INVOKE", target = "Lcom/hedge/hedges_bestiary/entity/types/TamableFlyer;switchNav(Z)V"),
            require = 0
    )
    private void coo$matchNavigationToFlight(TamableFlyer flyer, boolean flying, Operation<Void> original) {
        original.call(flyer, CoOConfig.hedgesbestiaryFixFlyerNavigationLoop ? flyer.isFlying() : flying);
    }
}
