package com.misanthropy.collections_of_optimizations.core;

import java.lang.ref.WeakReference;
import java.util.Map;

final class TranslucentRendererCache {

    private final Class<?> marker;
    private WeakReference<Map<?, ?>> entities = new WeakReference<>(null);
    private WeakReference<Map<?, ?>> players = new WeakReference<>(null);
    private boolean empty;

    TranslucentRendererCache(Class<?> marker) {
        this.marker = marker;
    }

    boolean noneIn(Map<?, ?> renderers, Map<?, ?> skins) {
        if (entities.get() != renderers || players.get() != skins) {
            empty = !containsMarker(renderers) && !containsMarker(skins);
            entities = new WeakReference<>(renderers);
            players = new WeakReference<>(skins);
        }
        return empty;
    }

    private boolean containsMarker(Map<?, ?> renderers) {
        for (Object renderer : renderers.values()) {
            if (marker.isInstance(renderer)) {
                return true;
            }
        }
        return false;
    }
}
