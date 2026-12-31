package com.misanthropy.collections_of_optimizations.core;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public final class HolderGrowth {

    private HolderGrowth() {
    }

    public static void reserve(Object list, int id) {
        if (list instanceof ObjectArrayList<?> array) {
            int capacity = array.elements().length;
            if (id >= capacity) {
                array.ensureCapacity(Math.max(id + 1, capacity + (capacity >> 1)));
            }
        }
    }
}
