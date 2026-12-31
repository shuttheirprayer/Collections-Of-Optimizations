package com.misanthropy.collections_of_optimizations.mixin.emf;

import com.misanthropy.collections_of_optimizations.core.EmfText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import traben.entity_model_features.models.jem_objects.EMFPartData;

@Mixin(value = EMFPartData.class, remap = false)
public abstract class MixinEmfPartData implements EmfText.Part {
    @Shadow String originalPart;

    @Override
    public String coo$originalPart() {
        return originalPart;
    }
}
