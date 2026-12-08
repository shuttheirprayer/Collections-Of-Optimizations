package com.misanthropy.collections_of_optimizations.mixin.hedgesbestiary;

import com.hedge.hedges_bestiary.config.HBConfig;
import com.hedge.hedges_bestiary.entity.types.HBTamableAnimal;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.hedge.hedges_bestiary.entity.ai.goal.HBTemptGoal", remap = false)
public abstract class MixinHBTemptGoal {

    @Shadow
    @Final
    private HBTamableAnimal animal;

    @WrapMethod(method = "m_8036_", require = 0)
    private boolean coo$checkTameFirst(Operation<Boolean> original) {
        if (CoOConfig.hedgesbestiaryTemptCheckTameFirst && HBConfig.BREEDING_REQUIRES_TAME
                && (!this.animal.isTamable() || !this.animal.isTame() || this.animal.getOwner() == null)) {
            return false;
        }
        return original.call();
    }
}
