package com.misanthropy.collections_of_optimizations.mixin.hedgesbestiary;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashMap;
import java.util.Map;

@Pseudo
@Mixin(targets = "com.hedge.hedges_bestiary.client.HBRenderTypes", remap = false)
public abstract class MixinHBBeamRenderType {

    @Unique
    private static final Map<ResourceLocation, RenderType> COO$BEAMS = new HashMap<>();

    @WrapMethod(method = "getBeam", require = 0)
    private static RenderType coo$cacheBeam(ResourceLocation texture, Operation<RenderType> original) {
        if (!CoOConfig.hedgesbestiaryCacheBeamRenderType) {
            return original.call(texture);
        }
        RenderType beam = COO$BEAMS.get(texture);
        if (beam == null) {
            beam = original.call(texture);
            COO$BEAMS.put(texture, beam);
        }
        return beam;
    }
}
