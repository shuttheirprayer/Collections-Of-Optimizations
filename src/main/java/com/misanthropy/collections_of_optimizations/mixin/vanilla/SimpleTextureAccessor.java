package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SimpleTexture.class)
public interface SimpleTextureAccessor {

    @Accessor("location")
    ResourceLocation coo$location();
}
