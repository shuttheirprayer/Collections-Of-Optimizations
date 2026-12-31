package com.misanthropy.collections_of_optimizations.core;

import it.unimi.dsi.fastutil.objects.AbstractReferenceSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterators;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;

final class EquippedItemSet<T> extends AbstractReferenceSet<T> {

    private final ArrayList<T> slots;
    private final ReferenceOpenHashSet<T> items = new ReferenceOpenHashSet<>(8);

    private EquippedItemSet(EquippedItemSet<T> previous, int prefix) {
        slots = new ArrayList<>(Math.max(8, prefix + 1));
        for (int i = 0; i < prefix; i++) {
            append(previous.slots.get(i));
        }
    }

    private void append(T item) {
        slots.add(item);
        items.add(item);
    }

    static <T> EquippedItemSet<T> accept(EquippedItemSet<T> previous, EquippedItemSet<T> building, int index, T item) {
        if (building == null) {
            if (previous != null && index < previous.slots.size() && previous.slots.get(index) == item) {
                return null;
            }
            building = new EquippedItemSet<>(previous, index);
        }
        building.append(item);
        return building;
    }

    static <T> Set<T> finish(EquippedItemSet<T> previous, EquippedItemSet<T> building, int count) {
        if (building != null) return building;
        if (count == 0) return Collections.emptySet();
        return previous.slots.size() == count ? previous : new EquippedItemSet<>(previous, count);
    }

    boolean anyInstanceOf(Class<?> type) {
        for (int i = 0; i < slots.size(); i++) {
            if (type.isInstance(slots.get(i))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public boolean contains(Object item) {
        return items.contains(item);
    }

    @Override
    public ObjectIterator<T> iterator() {
        return ObjectIterators.unmodifiable(items.iterator());
    }
}
