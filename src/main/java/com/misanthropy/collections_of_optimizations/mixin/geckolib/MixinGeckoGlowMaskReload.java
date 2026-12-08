package com.misanthropy.collections_of_optimizations.mixin.geckolib;

import com.misanthropy.collections_of_optimizations.core.GeckoGlowMask;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityModelSet.class)
public abstract class MixinGeckoGlowMaskReload {

    @Inject(method = "onResourceManagerReload", at = @At("RETURN"), require = 0)
    private void coo$dropGlowMasks(ResourceManager manager, CallbackInfo ci) {
        GeckoGlowMask.clear();
    }
}
