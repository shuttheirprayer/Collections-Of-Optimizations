package com.misanthropy.collections_of_optimizations.mixin.mekanism;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.google.common.collect.Table;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import java.util.Set;

@Pseudo
@Mixin(targets = "mekanism.common.lib.radiation.RadiationManager", remap = false)
public abstract class MixinSparseRadiation {
    @Shadow @Final private Table<?, ?, ?> radiationTable;

    @WrapOperation(method = "getRadiationLevelAndMaxMagnitude(Lmekanism/api/Coord4D;)Lmekanism/common/lib/radiation/RadiationManager$LevelAndMaxMagnitude;",
            at = @At(value = "INVOKE", target = "Lmekanism/api/Chunk3D;expand(I)Ljava/util/Set;"), require = 0)
    private Set<?> coo$checkSingleChunk(@Coerce Object center, int radius, Operation<Set<?>> original) {
        if (CoOConfig.mekanismSingleRadiationChunk && radius > 1 && radius <= 1024
                && radiationTable.rowKeySet().size() == 1 && center instanceof MixinChunkDimension dimension) {
            Object row = radiationTable.rowKeySet().iterator().next();
            ChunkPos from = (ChunkPos) center;
            ChunkPos to = (ChunkPos) row;
            if (Math.abs((long) from.x) + radius < Integer.MAX_VALUE && Math.abs((long) from.z) + radius < Integer.MAX_VALUE) {
                return dimension.coo$dimension() == ((MixinChunkDimension) row).coo$dimension()
                        && Math.abs((long) from.x - to.x) <= radius && Math.abs((long) from.z - to.z) <= radius
                        ? Set.of(row) : Set.of();
            }
        }
        return original.call(center, radius);
    }
}
