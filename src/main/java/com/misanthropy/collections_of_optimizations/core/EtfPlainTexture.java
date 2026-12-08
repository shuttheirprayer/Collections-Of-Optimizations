package com.misanthropy.collections_of_optimizations.core;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
import traben.entity_texture_features.features.ETFManager;
import traben.entity_texture_features.features.texture_handlers.ETFTexture;
import traben.entity_texture_features.utils.ETFVertexConsumer;

final class EtfPlainTexture {

    private EtfPlainTexture() {
    }

    static Object manager() {
        try {
            return ETFManager.getInstance();
        } catch (Throwable throwable) {
            return null;
        }
    }

    static boolean plain(ResourceLocation location) {
        try {
            ETFTexture texture = ETFManager.getInstance().getETFTextureNoVariation(location);
            return texture != null && !texture.isEmissive() && !texture.isEnchanted() && !texture.doesBlink() && !texture.doesBlink2();
        } catch (Throwable throwable) {
            return false;
        }
    }

    static boolean overlaid(VertexConsumer consumer) {
        try {
            ETFTexture texture = consumer instanceof ETFVertexConsumer etf ? etf.etf$getETFTexture() : null;
            return texture != null && (texture.isEmissive() || texture.isEnchanted());
        } catch (Throwable throwable) {
            return true;
        }
    }
}
