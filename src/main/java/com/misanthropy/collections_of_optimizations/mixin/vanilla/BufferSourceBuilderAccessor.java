package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MultiBufferSource.BufferSource.class)
public interface BufferSourceBuilderAccessor {

    @Accessor("builder")
    BufferBuilder coo$builder();
}
