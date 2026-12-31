package com.misanthropy.collections_of_optimizations.core;

import cofh.lib.client.renderer.entity.ITranslucentRenderer;
import com.google.common.collect.ImmutableMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;

public final class TranslucentEntityScan {

    private static final TranslucentRendererCache CACHE = new TranslucentRendererCache(ITranslucentRenderer.class);

    private TranslucentEntityScan() {
    }

    public static boolean empty(Minecraft minecraft, LevelRenderer levelRenderer) {
        if (!minecraft.isSameThread() || minecraft.level == null || levelRenderer.capturedFrustum != null) {
            return false;
        }
        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
        return dispatcher.getClass() == EntityRenderDispatcher.class
                && dispatcher.renderers instanceof ImmutableMap<?, ?>
                && dispatcher.playerRenderers instanceof ImmutableMap<?, ?>
                && CACHE.noneIn(dispatcher.renderers, dispatcher.playerRenderers);
    }
}
