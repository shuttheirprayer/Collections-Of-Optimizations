package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.PoiBlocks;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(ServerLevel.class)
public abstract class MixinServerLevelPoiSkip {

    @WrapOperation(method = "onBlockStateChange", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/village/poi/PoiTypes;forState(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"), require = 0)
    private Optional<Holder<PoiType>> coo$skipOrdinaryBlocks(BlockState state, Operation<Optional<Holder<PoiType>>> original) {
        if (CoOConfig.vanillaPoiSkip && state != null && PoiBlocks.isNever(state)) {
            return Optional.empty();
        }
        return original.call(state);
    }
}
