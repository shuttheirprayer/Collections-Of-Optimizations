package com.misanthropy.collections_of_optimizations.core;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class CameraShakeScanCache {

    private static final Map<Class<?>, List<? extends Entity>> CACHE = new Reference2ObjectOpenHashMap<>(16);

    private static final Map<Class<?>, AABB> BOXES = new Reference2ObjectOpenHashMap<>(16);

    private static final Map<String, Filtered> KEYED = new Reference2ObjectOpenHashMap<>(4);

    private static WeakReference<Level> scanned = new WeakReference<>(null);

    private static int stamp = Integer.MIN_VALUE;

    private CameraShakeScanCache() {
    }

    public static void register() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.addListener(CameraShakeScanCache::onLoggingOut);
            MinecraftForge.EVENT_BUS.addListener(CameraShakeScanCache::onLevelUnload);
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide() && event.getLevel() == scanned.get()) {
            clear();
        }
    }

    private static void clear() {
        stamp = Integer.MIN_VALUE;
        scanned.clear();
        CACHE.clear();
        BOXES.clear();
        KEYED.clear();
    }

    private static void refresh(Level level) {
        int now = ClientTickStamp.current();
        boolean changed = scanned.get() != level;
        if (stamp != now || changed) {
            stamp = now;
            if (changed) {
                scanned = new WeakReference<>(level);
            }
            CACHE.clear();
            BOXES.clear();
            KEYED.clear();
        }
    }

    public static List<Entity> get(Level level, Class<Entity> type, AABB box, Operation<List<Entity>> original) {
        return get(level, type, box, original, false);
    }

    public static <T extends Entity> List<T> getForIteration(Level level, Class<T> type, AABB box, Operation<List<T>> original) {
        return get(level, type, box, original, true);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> List<T> get(Level level, Class<T> type, AABB box, Operation<List<T>> original, boolean readOnly) {
        if (type == null || !Minecraft.getInstance().isSameThread()) {
            return original.call(level, type, box);
        }
        refresh(level);
        if (EntityPresence.skip(level, type)) {
            return readOnly ? Collections.emptyList() : new ArrayList<>(0);
        }
        List<T> cached = (List<T>) CACHE.get(type);
        if (cached == null) {
            cached = original.call(level, type, box);
            EntityPresence.verify(level, type, cached);
            CACHE.put(type, cached);
            BOXES.put(type, box);
            return cached;
        }
        if (!box.equals(BOXES.get(type))) {
            return original.call(level, type, box);
        }
        return cached;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity> List<T> get(String key, Level level, Class<T> type, AABB box,
                                                 Predicate<? super T> filter, Operation<List<T>> original) {
        if (!Minecraft.getInstance().isSameThread()) {
            return original.call(level, type, box, filter);
        }
        refresh(level);
        Filtered cached = KEYED.get(key);
        if (cached != null && cached.type == type && cached.filter == filter && cached.box.equals(box)) {
            return (List<T>) cached.entities;
        }
        List<T> found = original.call(level, type, box, filter);
        KEYED.put(key, new Filtered(type, box, filter, found));
        return found;
    }

    private record Filtered(Class<?> type, AABB box, Predicate<?> filter, List<? extends Entity> entities) {}
}
