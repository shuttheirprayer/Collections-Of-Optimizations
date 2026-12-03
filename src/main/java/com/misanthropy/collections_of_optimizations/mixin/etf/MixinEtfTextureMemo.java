package com.misanthropy.collections_of_optimizations.mixin.etf;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import traben.entity_texture_features.features.ETFManager;
import traben.entity_texture_features.features.texture_handlers.ETFTexture;

import java.util.concurrent.ConcurrentHashMap;

@Mixin(value = ETFManager.class, remap = false)
public abstract class MixinEtfTextureMemo {

    @Unique
    private final ConcurrentHashMap<ResourceLocation, ETFTexture> coo$textures = new ConcurrentHashMap<>();

    @WrapMethod(method = "getOrCreateETFTexture", require = 0)
    private ETFTexture coo$memoTexture(ResourceLocation id, Operation<ETFTexture> original) {
        if (!CoOConfig.etfTextureMemo || id == null) {
            return original.call(id);
        }
        ETFTexture texture = this.coo$textures.get(id);
        if (texture != null) {
            return texture;
        }
        texture = original.call(id);
        if (texture != null) {
            if (this.coo$textures.size() >= 8192) {
                this.coo$textures.clear();
            }
            this.coo$textures.put(id, texture);
        }
        return texture;
    }
}
