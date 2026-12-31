package com.misanthropy.collections_of_optimizations.mixin.goety;

import com.Polarice3.Goety.common.entities.ally.spider.SpiderServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.AbstractSkeletonServant;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.Polarice3.Goety.common.entities.neutral.BlazeServant;
import com.Polarice3.Goety.config.SpellConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EntityPresence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {
        "com.Polarice3.Goety.common.blocks.entities.BlazingCageBlockEntity",
        "com.Polarice3.Goety.common.blocks.entities.GravestoneBlockEntity",
        "com.Polarice3.Goety.common.blocks.entities.OssuaryBlockEntity",
        "com.Polarice3.Goety.common.blocks.entities.SpiderNestBlockEntity"
}, remap = false)
public abstract class MixinTrainingServants {

    @WrapOperation(
            method = "summonLimit()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getAllEntities()Ljava/lang/Iterable;", remap = true),
            remap = false,
            require = 0
    )
    private Iterable<Entity> coo$trainingServants(ServerLevel level, Operation<Iterable<Entity>> original) {
        if (!CoOConfig.goetyNarrowTrainingScan) {
            return original.call(level);
        }
        return switch (MixinTrainingServants.class.getName()) {
            case "com.Polarice3.Goety.common.blocks.entities.BlazingCageBlockEntity" ->
                    EntityPresence.trackedForLimit(level, BlazeServant.class, SpellConfig.BlazeLimit.get(), original);
            case "com.Polarice3.Goety.common.blocks.entities.GravestoneBlockEntity" ->
                    EntityPresence.trackedForLimit(level, ZombieServant.class, SpellConfig.ZombieLimit.get(), original);
            case "com.Polarice3.Goety.common.blocks.entities.OssuaryBlockEntity" ->
                    EntityPresence.trackedForLimit(level, AbstractSkeletonServant.class, SpellConfig.SkeletonLimit.get(), original);
            case "com.Polarice3.Goety.common.blocks.entities.SpiderNestBlockEntity" ->
                    EntityPresence.trackedForLimit(level, SpiderServant.class, SpellConfig.SpiderLimit.get(), original);
            default -> original.call(level);
        };
    }
}
