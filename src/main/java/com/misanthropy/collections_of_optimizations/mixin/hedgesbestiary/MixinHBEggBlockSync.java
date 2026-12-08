package com.misanthropy.collections_of_optimizations.mixin.hedgesbestiary;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.hedge.hedges_bestiary.blocks.EggBlockEntity;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.hedge.hedges_bestiary.blocks.EggBlockEntity", remap = false)
public abstract class MixinHBEggBlockSync {

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;m_7260_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;I)V"
            ),
            require = 0
    )
    private void coo$skipEggResync(Level level, BlockPos pos, BlockState oldState, BlockState newState, int flags, Operation<Void> original) {
        if (!CoOConfig.hedgesbestiarySkipEggBlockSync) {
            original.call(level, pos, oldState, newState, flags);
        }
    }

    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lcom/hedge/hedges_bestiary/blocks/EggBlockEntity;m_6596_()V"),
            require = 0
    )
    private void coo$markEggChunkDirty(EggBlockEntity egg, Operation<Void> original) {
        BlockEntity blockEntity = egg;
        Level level = blockEntity.getLevel();
        if (!CoOConfig.hedgesbestiarySkipEggBlockSync || level == null) {
            original.call(egg);
            return;
        }
        level.blockEntityChanged(blockEntity.getBlockPos());
    }
}
