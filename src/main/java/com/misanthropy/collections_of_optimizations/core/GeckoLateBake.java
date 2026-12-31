package com.misanthropy.collections_of_optimizations.core;

import com.google.common.collect.ForwardingMap;
import com.google.common.util.concurrent.Futures;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.molang.MolangParser;
import software.bernie.geckolib.loading.object.BakedAnimations;
import software.bernie.geckolib.util.JsonUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class GeckoLateBake {

    private static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations");
    private static final int LARGE = 512 * 1024;
    private static final ExecutorService WORKER = worker();

    private GeckoLateBake() {
    }

    private static ExecutorService worker() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 10L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), task -> {
            Thread thread = new Thread(task, "CoO mob animations");
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY);
            return thread;
        });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    public static BakedAnimations load(ResourceLocation file, String json) {
        if (json.length() < LARGE || !(MolangParser.VARIABLES instanceof ConcurrentMap)) {
            return bake(json);
        }
        Late late = new Late(file, json);
        WORKER.execute(late.task);
        return new BakedAnimations(late);
    }

    private static BakedAnimations bake(String json) {
        GeckoShare.touch();
        JsonObject root = GsonHelper.fromJson(JsonUtil.GEO_GSON, json, JsonObject.class);
        BakedAnimations baked = JsonUtil.GEO_GSON.fromJson(GsonHelper.getAsJsonObject(root, "animations"), BakedAnimations.class);
        GeckoShare.touch();
        return baked;
    }

    private static final class Late extends ForwardingMap<String, Animation> {
        private final FutureTask<Map<String, Animation>> task;
        private volatile Map<String, Animation> ready;
        private volatile Thread baker;

        private Late(ResourceLocation file, String json) {
            task = new FutureTask<>(() -> {
                baker = Thread.currentThread();
                long begin = System.nanoTime();
                try {
                    ready = bake(json).animations();
                    LOGGER.debug("Baked {} in {} ms", file, (System.nanoTime() - begin) / 1_000_000L);
                } catch (Throwable t) {
                    LOGGER.error("Could not load the animations of {}", file, t);
                    ready = Map.of();
                } finally {
                    baker = null;
                }
                return ready;
            });
        }

        @Override
        protected Map<String, Animation> delegate() {
            Map<String, Animation> result = ready;
            return result != null ? result : await();
        }

        private Map<String, Animation> await() {
            Thread busy = baker;
            if (busy != null && busy.getPriority() < Thread.NORM_PRIORITY) {
                busy.setPriority(Thread.NORM_PRIORITY);
            }
            task.run();
            return Futures.getUnchecked(task);
        }
    }
}
