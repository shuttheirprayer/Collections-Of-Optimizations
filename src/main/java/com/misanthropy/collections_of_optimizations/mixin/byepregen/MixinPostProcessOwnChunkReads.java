package com.misanthropy.collections_of_optimizations.mixin.byepregen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.core.PostProcessReads;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.moepus.byepregen.worldgen.postprocess.PostProcessingContext$PostProcess", remap = false)
public abstract class MixinPostProcessOwnChunkReads {

    @Shadow
    @Final
    private LevelChunk levelChunk;

    @WrapOperation(
            method = "getBlockState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;m_8055_(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"),
            require = 0
    )
    private BlockState coo$readOwnChunk(ServerLevel level, BlockPos pos, Operation<BlockState> original) {
        if (PostProcessReads.ownChunk) {
            ChunkPos own = this.levelChunk.getPos();
            if (pos.getX() >> 4 == own.x && pos.getZ() >> 4 == own.z && !level.isOutsideBuildHeight(pos)) {
                return this.levelChunk.getBlockState(pos);
            }
        }
        return original.call(level, pos);
    }
}
