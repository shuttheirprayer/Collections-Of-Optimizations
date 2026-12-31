package com.misanthropy.collections_of_optimizations.mixin.saintsdragons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EntityPresence;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.leon.saintsdragons.client.camera.IgnivorusSkyfallScreenEffects", remap = false)
public abstract class MixinIgnivorusSkyfallScan {

    @Unique
    private static Class<?> coo$dragonClass;

    @WrapOperation(
            method = "sample",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;",
                    remap = true
            ),
            require = 0
    )
    private static Iterable<Entity> coo$dragonsOnly(ClientLevel level, Operation<Iterable<Entity>> original) {
        if (!CoOConfig.saintsdragonsCacheSkyfallScan) {
            return original.call(level);
        }
        Class<?> dragon = coo$dragonClass;
        if (dragon == null) {
            try {
                dragon = Class.forName("com.leon.saintsdragons.server.entity.dragons.ignivorus.Ignivorus", false, Entity.class.getClassLoader());
            } catch (ClassNotFoundException e) {
                return original.call(level);
            }
            coo$dragonClass = dragon;
        }
        return EntityPresence.trackedForLimit(level, dragon, 1, original);
    }
}
