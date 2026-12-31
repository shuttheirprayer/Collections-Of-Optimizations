package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.misanthropy.collections_of_optimizations.core.PoiBlocks;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Block.class)
public abstract class MixinBlockPoiAnswer implements PoiBlocks.Holder {

    @Unique
    private int coo$poiAnswer;

    @Override
    public int coo$poiAnswer() {
        return this.coo$poiAnswer;
    }

    @Override
    public void coo$setPoiAnswer(int answer) {
        this.coo$poiAnswer = answer;
    }
}
