package com.misanthropy.collections_of_optimizations.mixin.goetyawaken;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EntityPresence;
import com.misanthropy.collections_of_optimizations.core.GoetyTrailTypes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.k1sak1.goetyawaken.client.events.ClientTrailHandler", remap = false)
public abstract class MixinGoetyAwakenTrailScan {

    @WrapOperation(method = {"drawTrails", "onTailTick"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;", remap = true), require = 0)
    private static Iterable<Entity> coo$ownEntities(ClientLevel level, Operation<Iterable<Entity>> original) {
        if (!CoOConfig.goetyawakenIndexTrails) {
            return original.call(level);
        }
        return EntityPresence.trackedGroup(level, GoetyTrailTypes.OWNERS, original);
    }
}
