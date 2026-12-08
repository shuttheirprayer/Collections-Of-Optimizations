package com.misanthropy.collections_of_optimizations.core;

import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.concurrent.ConcurrentHashMap;

public final class SharedRawAnimations {

    public static final RawAnimation BUILDER = RawAnimation.begin();

    private static final ConcurrentHashMap<String, RawAnimation> LOOPS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, RawAnimation> PLAYS = new ConcurrentHashMap<>();

    private SharedRawAnimations() {
    }

    public static RawAnimation loop(String name) {
        if (name == null) {
            return RawAnimation.begin().thenLoop(null);
        }
        RawAnimation cached = LOOPS.get(name);
        if (cached == null) {
            cached = RawAnimation.begin().thenLoop(name);
            LOOPS.put(name, cached);
        }
        return cached;
    }

    public static RawAnimation play(String name) {
        if (name == null) {
            return RawAnimation.begin().thenPlay(null);
        }
        RawAnimation cached = PLAYS.get(name);
        if (cached == null) {
            cached = RawAnimation.begin().thenPlay(name);
            PLAYS.put(name, cached);
        }
        return cached;
    }
}
