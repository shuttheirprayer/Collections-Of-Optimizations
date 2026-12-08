package com.misanthropy.collections_of_optimizations.mixin.monsterexpansion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.ForgeHooks;
import net.saksolm.monsterexpansion.entity.custom.LargeMonsterPartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class MixinMEPartSkipLivingTickEvent {

    @WrapOperation(method = "tick", require = 0,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraftforge/common/ForgeHooks;onLivingTick(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean coo$skipPartLivingTickEvent(LivingEntity entity, Operation<Boolean> original) {
        if (CoOConfig.monsterexpansionSkipPartLivingTickEvent && entity instanceof LargeMonsterPartEntity<?>) {
            return false;
        }
        return original.call(entity);
    }
}
