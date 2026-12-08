package com.misanthropy.collections_of_optimizations.mixin.embeddium;

import com.misanthropy.collections_of_optimizations.core.EntityRenderLookups;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import me.jellysquid.mods.sodium.client.render.vertex.serializers.VertexSerializerRegistryImpl;
import net.caffeinemc.mods.sodium.api.vertex.serializer.VertexSerializer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.concurrent.locks.StampedLock;

@Mixin(value = VertexSerializerRegistryImpl.class, remap = false)
public abstract class MixinVertexSerializerRegistrySnapshot {

    @Shadow
    @Final
    private Long2ReferenceMap<VertexSerializer> cache;

    @Shadow
    @Final
    private StampedLock lock;

    @Unique
    private volatile Long2ReferenceOpenHashMap<VertexSerializer> coo$snapshot = new Long2ReferenceOpenHashMap<>();

    @Overwrite
    private VertexSerializer find(long key) {
        if (EntityRenderLookups.enabled) {
            VertexSerializer known = this.coo$snapshot.get(key);
            if (known != null) {
                return known;
            }
        }
        VertexSerializer serializer;
        long stamp = this.lock.readLock();
        try {
            serializer = this.cache.get(key);
        } finally {
            this.lock.unlockRead(stamp);
        }
        if (serializer != null && EntityRenderLookups.enabled) {
            Long2ReferenceOpenHashMap<VertexSerializer> next = new Long2ReferenceOpenHashMap<>(this.coo$snapshot);
            next.put(key, serializer);
            this.coo$snapshot = next;
        }
        return serializer;
    }
}
