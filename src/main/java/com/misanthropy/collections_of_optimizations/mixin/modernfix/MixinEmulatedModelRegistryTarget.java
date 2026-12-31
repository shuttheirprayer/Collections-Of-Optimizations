package com.misanthropy.collections_of_optimizations.mixin.modernfix;

import com.misanthropy.collections_of_optimizations.core.ForwardingRegistry;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import org.embeddedt.modernfix.forge.dynresources.ModelBakeEventHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;

@Mixin(value = ModelBakeEventHelper.EmulatedModelRegistry.class, remap = false)
public abstract class MixinEmulatedModelRegistryTarget implements ForwardingRegistry {

    @Shadow
    protected abstract Map<ResourceLocation, BakedModel> delegate();

    @Override
    public Map<ResourceLocation, BakedModel> coo$target() {
        return this.delegate();
    }
}
