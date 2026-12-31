package com.misanthropy.collections_of_optimizations.mixin.mowziesmobs;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {
        "com.bobmowzie.mowziesmobs.client.model.entity.ModelFrostmaw"
}, remap = false, priority = 10000)
public abstract class MixinMowzieHugeMethods {
}
