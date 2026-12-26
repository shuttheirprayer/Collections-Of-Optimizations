package com.misanthropy.collections_of_optimizations.mixin.epicfight;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "yesman.epicfight.client.particle.AnimationTrailParticle", remap = false)
public abstract class MixinAnimationTrailParticle {

    @WrapMethod(method = "createNextCurve()V", require = 0)
    private void coo$discardInvalidTrail(Operation<Void> original) {
        try {
            original.call();
        } catch (IllegalArgumentException ex) {
            if (!CoOConfig.epicfightDiscardInvalidTrails || ex.getMessage() == null
                    || !ex.getMessage().startsWith("Failed to get joint path index for ")) {
                throw ex;
            }
            ((Particle) (Object) this).remove();
        }
    }
}
