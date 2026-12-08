package com.misanthropy.collections_of_optimizations.core;

import java.util.concurrent.atomic.AtomicInteger;

public final class TickingChanges {

    public static final AtomicInteger VERSION = new AtomicInteger();

    public static volatile boolean reuseVerdicts = true;

    public static volatile boolean flipsOnly = true;

    private TickingChanges() {
    }
}
