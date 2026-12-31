package com.misanthropy.collections_of_optimizations.core;

public final class CrashReportPreload {

    private static Thread thread;
    private static Throwable failure;

    private CrashReportPreload() {
    }

    public static void start(Runnable preload) {
        if (!EarlySwitch.read("vanilla", "preloadCrashReportAside", true)) {
            preload.run();
            return;
        }
        thread = new Thread(() -> {
            try {
                preload.run();
            } catch (Throwable thrown) {
                failure = thrown;
            }
        }, "CoO crash report preload");
        thread.setDaemon(true);
        thread.setContextClassLoader(Thread.currentThread().getContextClassLoader());
        thread.start();
    }

    public static void join() {
        Thread running = thread;
        if (running == null) {
            return;
        }
        thread = null;
        try {
            running.join();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        if (failure instanceof RuntimeException runtime) {
            throw runtime;
        }
        if (failure instanceof Error error) {
            throw error;
        }
    }
}
