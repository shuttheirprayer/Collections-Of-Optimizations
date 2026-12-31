package com.misanthropy.collections_of_optimizations.core;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class InsertionOrderedLinkedSet<K> extends ObjectLinkedOpenHashSet<K> {

    private ObjectArrayList<K> order;
    private volatile Supplier<InsertionOrderedLinkedSet<K>> again;

    public InsertionOrderedLinkedSet(int expected) {
        super(expected);
        this.order = new ObjectArrayList<>(expected);
    }

    ObjectArrayList<K> inOrder() {
        return this.again == null ? this.order : null;
    }

    synchronized void letGo(Supplier<InsertionOrderedLinkedSet<K>> again) {
        this.again = again;
        this.take(new InsertionOrderedLinkedSet<>(0));
    }

    private void wake() {
        if (this.again != null) {
            this.refill();
        }
    }

    private synchronized void refill() {
        Supplier<InsertionOrderedLinkedSet<K>> supplier = this.again;
        if (supplier != null) {
            this.take(supplier.get());
            this.again = null;
        }
    }

    private void take(InsertionOrderedLinkedSet<K> from) {
        this.key = from.key;
        this.link = from.link;
        this.mask = from.mask;
        this.n = from.n;
        this.maxFill = from.maxFill;
        this.containsNull = from.containsNull;
        this.first = from.first;
        this.last = from.last;
        this.size = from.size;
        this.order = from.order;
    }

    @Override
    public boolean addAll(Collection<? extends K> keys) {
        this.wake();
        return super.addAll(keys);
    }

    @Override
    public boolean contains(Object key) {
        this.wake();
        return super.contains(key);
    }

    @Override
    public K get(Object key) {
        this.wake();
        return super.get(key);
    }

    @Override
    public int size() {
        this.wake();
        return super.size();
    }

    @Override
    public boolean isEmpty() {
        this.wake();
        return super.isEmpty();
    }

    @Override
    public K first() {
        this.wake();
        return super.first();
    }

    @Override
    public K last() {
        this.wake();
        return super.last();
    }

    @Override
    public boolean trim() {
        this.wake();
        return super.trim();
    }

    @Override
    public boolean trim(int size) {
        this.wake();
        return super.trim(size);
    }

    @Override
    public int hashCode() {
        this.wake();
        return super.hashCode();
    }

    @Override
    public boolean add(K key) {
        this.wake();
        boolean added = super.add(key);
        ObjectArrayList<K> keys = this.order;
        if (added && keys != null) {
            keys.add(key);
        }
        return added;
    }

    @Override
    public K addOrGet(K key) {
        this.wake();
        this.order = null;
        return super.addOrGet(key);
    }

    @Override
    public boolean remove(Object key) {
        this.wake();
        this.order = null;
        return super.remove(key);
    }

    @Override
    public K removeFirst() {
        this.wake();
        this.order = null;
        return super.removeFirst();
    }

    @Override
    public K removeLast() {
        this.wake();
        this.order = null;
        return super.removeLast();
    }

    @Override
    public boolean addAndMoveToFirst(K key) {
        this.wake();
        this.order = null;
        return super.addAndMoveToFirst(key);
    }

    @Override
    public boolean addAndMoveToLast(K key) {
        this.wake();
        this.order = null;
        return super.addAndMoveToLast(key);
    }

    @Override
    public void clear() {
        this.wake();
        this.order = null;
        super.clear();
    }

    @Override
    public ObjectListIterator<K> iterator() {
        this.wake();
        ObjectArrayList<K> keys = this.order;
        if (keys == null) {
            return super.iterator();
        }
        return new OrderIterator(keys.elements(), keys.size());
    }

    @Override
    public ObjectListIterator<K> iterator(K from) {
        this.wake();
        this.order = null;
        return super.iterator(from);
    }

    @Override
    @SuppressWarnings("unchecked")
    public InsertionOrderedLinkedSet<K> clone() {
        this.wake();
        InsertionOrderedLinkedSet<K> copy = (InsertionOrderedLinkedSet<K>) super.clone();
        ObjectArrayList<K> keys = this.order;
        copy.order = keys == null ? null : keys.clone();
        return copy;
    }

    @Override
    public void forEach(Consumer<? super K> action) {
        this.wake();
        ObjectArrayList<K> keys = this.order;
        if (keys == null) {
            super.forEach(action);
            return;
        }
        K[] elements = keys.elements();
        int size = keys.size();
        for (int i = 0; i < size; i++) {
            action.accept(elements[i]);
        }
    }

    private final class OrderIterator implements ObjectListIterator<K> {
        private final K[] elements;
        private final int size;
        private int next;
        private int last = -1;

        private OrderIterator(K[] elements, int size) {
            this.elements = elements;
            this.size = size;
        }

        @Override
        public boolean hasNext() {
            return this.next < this.size;
        }

        @Override
        public boolean hasPrevious() {
            return this.next > 0;
        }

        @Override
        public K next() {
            if (this.next >= this.size) {
                throw new NoSuchElementException();
            }
            this.last = this.next;
            return this.elements[this.next++];
        }

        @Override
        public K previous() {
            if (this.next <= 0) {
                throw new NoSuchElementException();
            }
            this.last = --this.next;
            return this.elements[this.next];
        }

        @Override
        public int nextIndex() {
            return this.next;
        }

        @Override
        public int previousIndex() {
            return this.next - 1;
        }

        @Override
        public void remove() {
            if (this.last < 0) {
                throw new IllegalStateException();
            }
            InsertionOrderedLinkedSet.this.remove(this.elements[this.last]);
            this.last = -1;
        }
    }
}
