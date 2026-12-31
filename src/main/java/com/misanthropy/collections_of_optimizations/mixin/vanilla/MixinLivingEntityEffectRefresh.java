package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.UnchangedEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntityEffectRefresh {

    @WrapOperation(method = "onEffectUpdated", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;removeAttributeModifiers(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/attributes/AttributeMap;I)V"), require = 0)
    private void coo$keepSameModifiers(MobEffect effect, LivingEntity entity, AttributeMap attributes, int amplifier, Operation<Void> original, @Share("same") LocalBooleanRef same) {
        same.set(CoOConfig.vanillaKeepRefreshedEffects && UnchangedEffects.alreadyApplied(effect, attributes, amplifier));
        if (!same.get()) {
            original.call(effect, entity, attributes, amplifier);
        }
    }

    @WrapOperation(method = "onEffectUpdated", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;addAttributeModifiers(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/attributes/AttributeMap;I)V"), require = 0)
    private void coo$addChangedModifiers(MobEffect effect, LivingEntity entity, AttributeMap attributes, int amplifier, Operation<Void> original, @Share("same") LocalBooleanRef same) {
        if (!same.get()) {
            original.call(effect, entity, attributes, amplifier);
        }
    }
}
