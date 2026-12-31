package com.misanthropy.collections_of_optimizations.mixin.enderstorage;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.HashSet;
import java.util.Map;

@Pseudo
@Mixin(targets = "codechicken.enderstorage.network.TankSynchroniser$PlayerItemTankCache", remap = false)
public abstract class MixinEmptyTankCache {

    @Shadow @Final private boolean client;
    @Shadow @Final private Map<?, ?> tankStates;
    @Shadow private HashSet<?> a_visible;
    @Shadow private HashSet<?> b_visible;

    @WrapMethod(method = "update()V", require = 0)
    private void coo$skipEmptyCache(Operation<Void> original) {
        if (CoOConfig.enderstorageSkipEmptyTankCaches && this.tankStates.isEmpty()
                && (!this.client || this.a_visible.isEmpty() && this.b_visible.isEmpty())) {
            return;
        }
        original.call();
    }
}
