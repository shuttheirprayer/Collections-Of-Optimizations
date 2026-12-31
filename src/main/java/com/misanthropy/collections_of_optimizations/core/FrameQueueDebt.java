package com.misanthropy.collections_of_optimizations.core;

public final class FrameQueueDebt {
    private int overruns;
    private long since;

    public void clear() {
        overruns = 0;
        since = 0L;
    }

    void finish(boolean deferred, long now) {
        if (!deferred) {
            clear();
        } else {
            if (overruns < Integer.MAX_VALUE) {
                overruns++;
            }
            if (since == 0L) {
                since = now;
            }
        }
    }

    int overruns() {
        return overruns;
    }

    long since() {
        return since;
    }
}
