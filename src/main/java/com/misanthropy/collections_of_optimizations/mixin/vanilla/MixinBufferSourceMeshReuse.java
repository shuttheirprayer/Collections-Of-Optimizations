package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.misanthropy.collections_of_optimizations.core.EntityMeshReuse;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiBufferSource.BufferSource.class)
public abstract class MixinBufferSourceMeshReuse {

    @ModifyReturnValue(method = "getBuffer", at = @At("RETURN"))
    private VertexConsumer coo$recordBypass(VertexConsumer target, RenderType type) {
        return EntityMeshReuse.captureBypass((MultiBufferSource) this, type, target);
    }
}
