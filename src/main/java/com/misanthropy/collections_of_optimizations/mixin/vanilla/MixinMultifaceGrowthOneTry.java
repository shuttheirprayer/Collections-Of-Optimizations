package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultifaceGrowthFeature.class)
public abstract class MixinMultifaceGrowthOneTry {

    @ModifyExpressionValue(method = "place", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/feature/configurations/MultifaceGrowthConfiguration;searchRange:I"), require = 0)
    private int coo$testEachNeighbourOnce(int range) {
        return CoOConfig.vanillaMultifaceTestOnce ? Math.min(range, 1) : range;
    }
}
