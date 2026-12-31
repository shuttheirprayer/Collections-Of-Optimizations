package com.misanthropy.collections_of_optimizations.core;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.GameShuttingDownEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class WarmClasses {

    private static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations");
    private static final int MAX_CLASSES = 40000;
    private static final String THREAD_NAME = "CoO class warmup";
    private static final long RECORD_NANOS = Duration.ofMinutes(15).toNanos();
    private static final int WORLD_TICKS_BEFORE_STOP = 200;

    private static volatile boolean stopPreload;
    private static boolean started;
    private static boolean recording;
    private static long recordStart;
    private static int worldTicks;
    private static java.lang.invoke.MethodHandle loaded;
    private static ClassLoader[] loaders = new ClassLoader[0];
    private static int[] read = new int[0];
    private static int[] inWorld;
    private static int[] afterPreload;
    private static Set<String> gone = Set.of();
    private static List<String> known = List.of();
    private static Set<String> knownHot = Set.of();

    private WarmClasses() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(WarmClasses::onScreenOpening);
        MinecraftForge.EVENT_BUS.addListener(WarmClasses::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(WarmClasses::onShutdown);
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("collections_of_optimizations").resolve("warm-classes.txt");
    }

    private static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() == null || !CoOConfig.vanillaWarmClasses) {
            return;
        }
        if (started) {
            if (recording && event.getNewScreen() instanceof TitleScreen) {
                save();
            }
            return;
        }
        started = true;
        try {
            Path path = file();
            List<String> names = new ArrayList<>();
            Set<String> hot = new HashSet<>();
            if (Files.exists(path)) {
                try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String name = line.trim();
                        boolean isHot = name.startsWith("!");
                        if (isHot) name = name.substring(1);
                        if (!loadable(name)) continue;
                        names.add(name);
                        if (isHot) hot.add(name);
                    }
                }
            }
            known = names;
            knownHot = hot;
        } catch (Throwable t) {
            known = List.of();
            knownHot = new HashSet<>();
        }
        startRecording();
        if (!known.isEmpty()) {
            List<String> names = hotFirst(known, knownHot);
            ClassLoader loader = Minecraft.class.getClassLoader();
            Set<String> missing = ConcurrentHashMap.newKeySet();
            gone = missing;
            Thread thread = new Thread(() -> preload(names, loader, missing), THREAD_NAME);
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY);
            thread.start();
        }
        if (!recording) releaseRecording();
    }

    private static void preload(List<String> names, ClassLoader loader, Set<String> missing) {
        long begin = System.nanoTime();
        int loaded = 0;
        for (String name : names) {
            if (stopPreload) {
                break;
            }
            try {
                Class.forName(name, false, loader);
                loaded++;
            } catch (ClassNotFoundException | NoClassDefFoundError gone) {
                missing.add(name);
            } catch (Throwable ignored) {
            }
        }
        LOGGER.info("Class warmup touched {} of {} classes in {} ms{}", loaded, names.size(), (System.nanoTime() - begin) / 1_000_000L,
                stopPreload ? ", stopped once the world was running" : "");
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !started || !recording && stopPreload) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && worldTicks < WORLD_TICKS_BEFORE_STOP + 20) {
            worldTicks++;
            if (worldTicks == WORLD_TICKS_BEFORE_STOP) {
                stopPreload = true;
            }
            if (worldTicks == WORLD_TICKS_BEFORE_STOP + 20 && recording) {
                afterPreload = sizes();
            }
        }
        if (recording && inWorld == null && (minecraft.level != null || minecraft.getSingleplayerServer() != null || minecraft.getConnection() != null)) {
            inWorld = sizes();
        }
        if (recording && System.nanoTime() - recordStart > RECORD_NANOS) {
            finishRecording();
        }
    }

    private static void onShutdown(GameShuttingDownEvent event) {
        stopPreload = true;
        finishRecording();
    }

    private static synchronized void finishRecording() {
        if (!recording) return;
        try {
            save();
        } finally {
            releaseRecording();
        }
    }

    private static void releaseRecording() {
        recording = false;
        known = List.of();
        knownHot = Set.of();
        gone = Set.of();
        loaded = null;
        loaders = new ClassLoader[0];
        read = new int[0];
        inWorld = afterPreload = null;
    }

    private static void startRecording() {
        try {
            java.lang.reflect.Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
            java.lang.reflect.Field lookupField = java.lang.invoke.MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
            java.lang.invoke.MethodHandles.Lookup lookup = (java.lang.invoke.MethodHandles.Lookup) unsafe.getObject(
                    unsafe.staticFieldBase(lookupField), unsafe.staticFieldOffset(lookupField));
            try {
                loaded = lookup.findGetter(ClassLoader.class, "classes", ArrayList.class);
            } catch (NoSuchFieldException e) {
                loaded = lookup.findGetter(ClassLoader.class, "classes", java.util.Vector.class);
            }
            Set<ClassLoader> found = new LinkedHashSet<>();
            found.add(Minecraft.class.getClassLoader());
            found.add(WarmClasses.class.getClassLoader());
            found.add(MinecraftForge.class.getClassLoader());
            found.add(FMLPaths.class.getClassLoader());
            found.add(LogManager.class.getClassLoader());
            found.add(com.google.common.collect.ImmutableList.class.getClassLoader());
            found.add(ClassLoader.getSystemClassLoader());
            found.add(ClassLoader.getPlatformClassLoader());
            found.remove(null);
            loaders = found.toArray(new ClassLoader[0]);
            read = sizes();
            recording = true;
            recordStart = System.nanoTime();
        } catch (Throwable t) {
            loaders = new ClassLoader[0];
            LOGGER.info("Class warmup recording is unavailable on this Java runtime, the warmup list is not updated");
        }
    }

    private static int[] sizes() {
        int[] out = new int[loaders.length];
        for (int i = 0; i < out.length; i++) {
            try {
                List<?> list = (List<?>) loaded.invoke(loaders[i]);
                synchronized (list) {
                    out[i] = list.size();
                }
            } catch (Throwable t) {
                out[i] = Integer.MAX_VALUE;
            }
        }
        return out;
    }

    private static Set<String> collect(List<String> seen) {
        Set<String> preloaded = null;
        for (int i = 0; i < loaders.length; i++) {
            Object[] fresh;
            try {
                List<?> list = (List<?>) loaded.invoke(loaders[i]);
                synchronized (list) {
                    if (read[i] >= list.size()) {
                        continue;
                    }
                    fresh = list.subList(read[i], list.size()).toArray();
                }
            } catch (Throwable t) {
                continue;
            }
            int newFrom = inWorld == null ? Integer.MAX_VALUE : inWorld[i];
            int anyFrom = afterPreload == null ? Integer.MAX_VALUE : afterPreload[i];
            for (int k = 0; k < fresh.length; k++) {
                String name = ((Class<?>) fresh[k]).getName();
                if (!loadable(name)) {
                    continue;
                }
                seen.add(name);
                int index = read[i] + k;
                if (index >= anyFrom) {
                    knownHot.add(name);
                } else if (index >= newFrom) {
                    if (preloaded == null) preloaded = new LinkedHashSet<>(known);
                    if (!preloaded.contains(name)) knownHot.add(name);
                }
            }
            read[i] += fresh.length;
        }
        return preloaded;
    }

    private static synchronized void save() {
        if (!recording) return;
        List<String> seen = new ArrayList<>();
        Set<String> merged = collect(seen);
        if (seen.isEmpty()) return;
        if (merged == null) merged = new LinkedHashSet<>(known);
        merged.removeAll(gone);
        merged.addAll(seen);
        knownHot.removeAll(gone);
        List<String> ordered = hotFirst(new ArrayList<>(merged), knownHot);
        if (ordered.size() > MAX_CLASSES) {
            ordered = new ArrayList<>(ordered.subList(0, MAX_CLASSES));
        }
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            Path temp = path.resolveSibling("warm-classes.txt.tmp");
            try (var writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (String name : ordered) {
                    if (knownHot.contains(name)) writer.write('!');
                    writer.write(name);
                    writer.newLine();
                }
            }
            Files.move(temp, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            known = ordered;
        } catch (Throwable t) {
            LOGGER.warn("Could not save the class warmup list", t);
        }
    }

    private static boolean loadable(String name) {
        return !name.isEmpty() && name.indexOf('/') < 0 && name.indexOf('[') < 0 && name.indexOf('+') < 0
                && !name.contains("$$Lambda") && !name.startsWith("java.lang.invoke.LambdaForm") && !name.startsWith("jdk.internal.reflect.Generated")
                && !name.startsWith("jdk.proxy") && !name.startsWith("com.sun.proxy");
    }

    private static List<String> hotFirst(List<String> names, Set<String> hot) {
        if (hot.isEmpty()) {
            return names;
        }
        List<String> out = new ArrayList<>(names.size());
        for (String n : names) {
            if (hot.contains(n)) {
                out.add(n);
            }
        }
        for (String n : names) {
            if (!hot.contains(n)) {
                out.add(n);
            }
        }
        return out;
    }
}
