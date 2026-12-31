package com.misanthropy.collections_of_optimizations.mixin.enigmaticdelicacy;

import auviotre.enigmatic.delicacy.registries.EnigmaticDelightEffects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;
import java.util.stream.Stream;

@Mixin(value = EnigmaticDelightEffects.DelightEffectEvents.class, remap = false)
public abstract class MixinDelightEffectEvents {

    @WrapOperation(
            method = {"onEffectRemove", "onEffectRemoveLow", "onEffectApply"},
            at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;anyMatch(Ljava/util/function/Predicate;)Z"),
            require = 0
    )
    private static boolean coo$compareDirectly(Stream<String> names, Predicate<String> lookup, Operation<Boolean> original, @Local MobEffect effect) {
        if (!CoOConfig.enigmaticdelicacyDirectEffectList) {
            return original.call(names, lookup);
        }
        return effect == EnigmaticDelightEffects.ASTRAL_DRUNKENNESS_EFFECT
                || effect == EnigmaticDelightEffects.ABYSS_CORRUPTION_EFFECT
                || effect == EnigmaticDelightEffects.HEALTH_CURSE_EFFECT
                || effect == EnigmaticDelightEffects.REDEMPTION_EFFECT;
    }
}
