package com.misanthropy.collections_of_optimizations.core;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

public final class TerraCurioGravityHookCanceller implements MixinCanceller {

    private static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations");

    private static final Map<String, String> REPLACEMENTS = Map.of(
            "org.confluence.mod.mixin.client.ClientEntityMixin",
            "com.misanthropy.collections_of_optimizations.mixin.terracurio.MixinTerraCurioGravityEntity",
            "org.confluence.mod.mixin.client.LivingEntityRendererMixin",
            "com.misanthropy.collections_of_optimizations.mixin.terracurio.MixinTerraCurioGravityRenderer");

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        String replacement = REPLACEMENTS.get(mixinClassName);
        if (replacement == null || !CoOMixinPlugin.willApply(replacement)) {
            return false;
        }
        LOGGER.info("Replacing {} with allocation free gravitation hooks", mixinClassName);
        return true;
    }
}
