package com.misanthropy.collections_of_optimizations.mixin.goety;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {
        "com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer$SummonZombieSpell",
        "com.Polarice3.Goety.common.entities.neutral.AbstractCairnNecromancer$SummonServantSpell",
        "com.Polarice3.Goety.common.entities.neutral.AbstractMossyNecromancer$SummonServantSpell",
        "com.Polarice3.Goety.common.entities.neutral.AbstractWitherNecromancer$SummonServantSpell",
        "com.Polarice3.Goety.common.entities.neutral.DrownedNecromancer$SummonServantSpell"
}, remap = false)
public abstract class MixinNecromancerCount {
    @Inject(method = "m_8036_()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void coo$skipIdleCount(CallbackInfoReturnable<Boolean> cir) {
        if (CoOConfig.goetySkipIdleSummonScan && ((MixinNecromancerOwner) this).coo$owner().getTarget() == null) {
            cir.setReturnValue(false);
        }
    }
}
