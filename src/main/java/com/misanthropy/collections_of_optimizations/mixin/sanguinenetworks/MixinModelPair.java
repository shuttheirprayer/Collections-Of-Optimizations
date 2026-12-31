package com.misanthropy.collections_of_optimizations.mixin.sanguinenetworks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.luna.sanguine_networks.util.Pair", remap = false)
public interface MixinModelPair {
    @Accessor("second") Object coo$second();
}
