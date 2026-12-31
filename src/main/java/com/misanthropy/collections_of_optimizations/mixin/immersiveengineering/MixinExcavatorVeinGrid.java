package com.misanthropy.collections_of_optimizations.mixin.immersiveengineering;

import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.excavator.MineralVein;
import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.VeinGrid;
import net.minecraft.server.level.ColumnPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Mixin(value = ExcavatorHandler.class, remap = false)
public abstract class MixinExcavatorVeinGrid {

    @WrapOperation(
            method = "generatePotentialVein",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Multimap;get(Ljava/lang/Object;)Ljava/util/Collection;"),
            require = 0
    )
    private static Collection<MineralVein> coo$veinsAroundNewOne(Multimap<Object, MineralVein> veins, Object dimension, Operation<Collection<MineralVein>> original, @Local(ordinal = 0) ColumnPos pos) {
        Collection<MineralVein> all = original.call(veins, dimension);
        return CoOConfig.immersiveEngineeringVeinGrid ? VeinGrid.near(dimension, all, pos) : all;
    }

    @WrapOperation(
            method = "getMineralWorldInfo(Lnet/minecraft/world/level/Level;Lnet/minecraft/server/level/ColumnPos;)Lblusunrize/immersiveengineering/api/excavator/MineralWorldInfo;",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Multimap;get(Ljava/lang/Object;)Ljava/util/Collection;"),
            require = 0
    )
    private static Collection<MineralVein> coo$veinsAroundColumn(Multimap<Object, MineralVein> veins, Object dimension, Operation<Collection<MineralVein>> original, @Local(argsOnly = true) ColumnPos pos) {
        Collection<MineralVein> all = original.call(veins, dimension);
        return CoOConfig.immersiveEngineeringVeinGrid ? VeinGrid.near(dimension, all, pos) : all;
    }
}
