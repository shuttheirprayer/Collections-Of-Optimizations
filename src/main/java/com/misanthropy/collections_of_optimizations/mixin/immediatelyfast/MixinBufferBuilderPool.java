package com.misanthropy.collections_of_optimizations.mixin.immediatelyfast;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.raphimc.immediatelyfast.feature.core.BufferBuilderPool;
import net.raphimc.immediatelyfast.injection.interfaces.IBufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.Arrays;

@Mixin(value = BufferBuilderPool.class, remap = false)
public abstract class MixinBufferBuilderPool {

    @Unique
    private static final ArrayList<BufferBuilder> coo$pool = new ArrayList<>(256);

    @Unique
    private static long[] coo$lastUsed = new long[256];

    @Unique
    private static int coo$cursor;

    @Unique
    private static long coo$lastCleanup;

    @WrapMethod(method = "get", require = 0)
    private static BufferBuilder coo$cursorGet(Operation<BufferBuilder> original) {
        if (!CoOConfig.immediatelyfastPoolCursor) {
            return original.call();
        }
        RenderSystem.assertOnRenderThread();
        long now = System.currentTimeMillis();
        if (coo$lastCleanup < now - 5000L) {
            coo$lastCleanup = now;
            coo$cleanup(now);
        }
        ArrayList<BufferBuilder> pool = coo$pool;
        int size = pool.size();
        int index = coo$cursor;
        for (int i = 0; i < size; i++, index++) {
            if (index >= size) {
                index = 0;
            }
            BufferBuilder builder = pool.get(index);
            if (!builder.building() && !((IBufferBuilder) builder).immediatelyFast$isReleased()) {
                coo$lastUsed[index] = now;
                coo$cursor = index + 1;
                return builder;
            }
        }
        BufferBuilder builder = new BufferBuilder(256);
        if (size == coo$lastUsed.length) {
            coo$lastUsed = Arrays.copyOf(coo$lastUsed, size * 2);
        }
        pool.add(builder);
        coo$lastUsed[size] = now;
        coo$cursor = size + 1;
        return builder;
    }

    @WrapMethod(method = "getAllocatedSize", require = 0)
    private static int coo$countCursorPool(Operation<Integer> original) {
        coo$cleanup(System.currentTimeMillis());
        return original.call() + coo$pool.size();
    }

    @Unique
    private static void coo$cleanup(long now) {
        ArrayList<BufferBuilder> pool = coo$pool;
        long[] lastUsed = coo$lastUsed;
        int kept = 0;
        for (int i = 0, size = pool.size(); i < size; i++) {
            BufferBuilder builder = pool.get(i);
            IBufferBuilder handle = (IBufferBuilder) builder;
            if (handle.immediatelyFast$isReleased()) {
                continue;
            }
            if (lastUsed[i] < now - 120000L && !builder.building()) {
                handle.immediatelyFast$release();
                continue;
            }
            pool.set(kept, builder);
            lastUsed[kept] = lastUsed[i];
            kept++;
        }
        for (int i = pool.size() - 1; i >= kept; i--) {
            pool.remove(i);
        }
        if (coo$cursor > kept) {
            coo$cursor = 0;
        }
    }
}
