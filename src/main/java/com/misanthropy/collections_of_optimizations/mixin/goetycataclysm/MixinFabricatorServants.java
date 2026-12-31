package com.misanthropy.collections_of_optimizations.mixin.goetycataclysm;

import com.Polarice3.goety_cataclysm.common.blocks.entities.FabricatorBlockEntity;
import com.Polarice3.goety_cataclysm.common.entities.ally.factory.WatcherServant;
import com.Polarice3.goety_cataclysm.config.GCSpellConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EntityPresence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = FabricatorBlockEntity.class, remap = false)
public abstract class MixinFabricatorServants {

    @WrapOperation(
            method = "summonLimit()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getAllEntities()Ljava/lang/Iterable;", remap = true),
            remap = false,
            require = 0
    )
    private Iterable<Entity> coo$watchers(ServerLevel level, Operation<Iterable<Entity>> original) {
        return CoOConfig.goetycataclysmNarrowFabricatorScan
                ? EntityPresence.trackedForLimit(level, WatcherServant.class, GCSpellConfig.WatcherLimit.get(), original)
                : original.call(level);
    }
}
