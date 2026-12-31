package com.misanthropy.collections_of_optimizations.mixin.mekanism;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.api.Chunk3D", remap = false)
public interface MixinChunkDimension {
    @Accessor("dimension") ResourceKey<Level> coo$dimension();
}
