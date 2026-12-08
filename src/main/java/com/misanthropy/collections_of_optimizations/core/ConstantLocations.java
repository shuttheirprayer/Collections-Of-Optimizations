package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

import java.util.concurrent.ConcurrentHashMap;

public final class ConstantLocations {

    private static final ConcurrentHashMap<String, ResourceLocation> BY_PATH = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, ResourceLocation> BY_ID = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<ResourceLocation, TagKey<?>> TAGS = new ConcurrentHashMap<>();

    private ConstantLocations() {
    }

    public static ResourceLocation of(String namespace, String path) {
        ResourceLocation cached = BY_PATH.get(path);
        if (cached != null && cached.getNamespace().equals(namespace)) {
            return cached;
        }
        ResourceLocation created = new ResourceLocation(namespace, path);
        BY_PATH.put(path, created);
        return created;
    }

    public static ResourceLocation of(String id) {
        ResourceLocation cached = BY_ID.get(id);
        if (cached == null) {
            cached = new ResourceLocation(id);
            BY_ID.put(id, cached);
        }
        return cached;
    }

    @SuppressWarnings("unchecked")
    public static <T> TagKey<T> tag(ResourceKey<? extends Registry<T>> registry, ResourceLocation id) {
        TagKey<?> cached = TAGS.get(id);
        if (cached != null && cached.registry() == registry) {
            return (TagKey<T>) cached;
        }
        TagKey<T> created = TagKey.create(registry, id);
        TAGS.put(id, created);
        return created;
    }
}
