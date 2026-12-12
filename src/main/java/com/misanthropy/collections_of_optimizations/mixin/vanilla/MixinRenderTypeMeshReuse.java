package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.misanthropy.collections_of_optimizations.core.EntityMeshReuse;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderType.class)
public abstract class MixinRenderTypeMeshReuse {

    @Inject(method = "end", at = @At("HEAD"))
    private void coo$meshReuseFlushBegin(BufferBuilder buffer, VertexSorting sorting, CallbackInfo ci) {
        EntityMeshReuse.foreignFlush(buffer);
        EntityMeshReuse.flushBegin();
    }

    @Inject(method = "end", at = @At("RETURN"))
    private void coo$meshReuseFlushEnd(BufferBuilder buffer, VertexSorting sorting, CallbackInfo ci) {
        EntityMeshReuse.flushEnd();
    }
}
