package com.misanthropy.collections_of_optimizations.mixin.goety;

import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer$SummoningSpellGoal", remap = false)
public interface MixinNecromancerOwner {
    @Accessor("this$0") AbstractNecromancer coo$owner();
}
