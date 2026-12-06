package com.misanthropy.collections_of_optimizations.mixin.etf;

import com.misanthropy.collections_of_optimizations.core.EntityMeshReuse;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import traben.entity_texture_features.features.texture_handlers.ETFTexture;
import traben.entity_texture_features.utils.ETFVertexConsumer;
import traben.entity_texture_features.utils.URenderTypeToVertexConsumer;

@Mixin(targets = "com.misanthropy.collections_of_optimizations.core.EntityMeshReuse$Sink", remap = false)
public abstract class MixinEntityMeshSinkEtf implements ETFVertexConsumer {

    @Shadow
    private VertexConsumer delegate;

    @Override
    public ETFTexture etf$getETFTexture() {
        return this.delegate instanceof ETFVertexConsumer etf ? etf.etf$getETFTexture() : null;
    }

    @Override
    public URenderTypeToVertexConsumer etf$getProvider() {
        URenderTypeToVertexConsumer provider = this.delegate instanceof ETFVertexConsumer etf ? etf.etf$getProvider() : null;
        if (provider == null) {
            return null;
        }
        MultiBufferSource recorder = EntityMeshReuse.recorderFor(provider.delegate);
        return recorder == provider.delegate ? provider : new URenderTypeToVertexConsumer(recorder);
    }

    @Override
    public RenderType etf$getRenderLayer() {
        return this.delegate instanceof ETFVertexConsumer etf ? etf.etf$getRenderLayer() : null;
    }

    @Override
    public void etf$initETFVertexConsumer(URenderTypeToVertexConsumer provider, RenderType renderLayer) {
        if (this.delegate instanceof ETFVertexConsumer etf) {
            etf.etf$initETFVertexConsumer(provider, renderLayer);
        }
    }
}
