package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.google.common.collect.ImmutableSet;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@Mixin(targets = "net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity")
public abstract class MixinBlockEntitySupport {

    @Unique private BlockEntityType<?> coo$validType;
    @Unique private BlockState coo$validState;
    @Unique private Set<Block> coo$validBlocks;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntityType;isValid(Lnet/minecraft/world/level/block/state/BlockState;)Z"), require = 0)
    private boolean coo$checkSupport(BlockEntityType<?> type, BlockState state, Operation<Boolean> original) {
        if (!CoOConfig.vanillaReuseBlockEntitySupport) {
            return original.call(type, state);
        }
        if (coo$validState != null && coo$validState == state && coo$validType == type && coo$validBlocks == type.validBlocks) {
            return true;
        }
        boolean valid = original.call(type, state);
        if (valid && type.getClass() == BlockEntityType.class && type.validBlocks instanceof ImmutableSet<?>
                && type.validBlocks.contains(state.getBlock())) {
            coo$validType = type;
            coo$validBlocks = type.validBlocks;
            coo$validState = state;
        } else if (coo$validState != null) {
            coo$validType = null;
            coo$validBlocks = null;
            coo$validState = null;
        }
        return valid;
    }
}
