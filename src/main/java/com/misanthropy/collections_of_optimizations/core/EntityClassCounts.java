package com.misanthropy.collections_of_optimizations.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Predicate;

final class EntityClassCounts<T> {

    private final IdentityHashMap<Class<?>, Kind<T>> kinds = new IdentityHashMap<>();
    private final IdentityHashMap<Object, Count<T>> queries = new IdentityHashMap<>();
    private boolean reliable = true;
    private int size;

    static <T> EntityClassCounts<T> from(Iterable<?> visible) {
        EntityClassCounts<T> counts = new EntityClassCounts<>();
        for (Object entity : visible) {
            counts.track(entity.getClass(), 1);
        }
        return counts;
    }

    boolean reliable() {
        return reliable;
    }

    void track(Class<?> type, int delta) {
        if (!reliable) {
            return;
        }
        Kind<T> kind = kinds.get(type);
        if (kind == null) {
            kind = register(type);
        }
        size += delta;
        kind.total += delta;
        if (kind.total < 0) {
            disable();
            return;
        }
        for (Match<T> match = kind.matches; match != null; match = match.next) {
            match.count.total += delta;
            match.count.selection = null;
        }
    }

    boolean covers(int visible) {
        if (reliable && visible != size) {
            disable();
        }
        return reliable;
    }

    void disable() {
        reliable = false;
        queries.clear();
        kinds.clear();
    }

    private Kind<T> register(Class<?> type) {
        Kind<T> kind = new Kind<>();
        queries.forEach((query, count) -> {
            if (count.matches.test(type)) {
                kind.add(count);
            }
        });
        kinds.put(type, kind);
        return kind;
    }

    boolean absent(Class<?> query) {
        Count<T> count = count(query);
        return count != null && count.total == 0;
    }

    Count<T> count(Class<?> query) {
        if (!reliable) {
            return null;
        }
        Count<T> count = queries.get(query);
        return count == null ? watch(query, query::isAssignableFrom) : count;
    }

    Count<T> count(ClassValue<Boolean> group) {
        if (!reliable) {
            return null;
        }
        Count<T> count = queries.get(group);
        return count == null ? watch(group, group::get) : count;
    }

    private Count<T> watch(Object query, Predicate<Class<?>> matches) {
        Count<T> count = new Count<>(this, matches);
        kinds.forEach((type, kind) -> {
            if (matches.test(type)) {
                kind.add(count);
                count.total += kind.total;
            }
        });
        queries.put(query, count);
        return count;
    }

    private static final class Kind<T> {
        int total;
        Match<T> matches;

        void add(Count<T> count) {
            matches = new Match<>(count, matches);
        }
    }

    static final class Count<T> {
        private final EntityClassCounts<T> owner;
        private final Predicate<Class<?>> matches;
        private int total;
        private List<T> selection;

        Count(EntityClassCounts<T> owner, Predicate<Class<?>> matches) {
            this.owner = owner;
            this.matches = matches;
        }

        boolean fewerThan(int minimum) {
            return total < minimum;
        }

        List<T> selected() {
            return total == 0 ? Collections.emptyList() : selection;
        }

        Iterable<T> collect(Iterable<T> source) {
            List<T> found = new ArrayList<>(total);
            for (T value : source) {
                if (matches.test(value.getClass())) {
                    found.add(value);
                }
            }
            if (found.size() != total) {
                owner.disable();
                return source;
            }
            selection = found;
            return found;
        }

        boolean agrees(Iterable<T> source) {
            List<T> cached = selected();
            int i = 0;
            for (T value : source) {
                if (matches.test(value.getClass())) {
                    if (i == total || cached != null && cached.get(i) != value) {
                        return false;
                    }
                    i++;
                }
            }
            return i == total;
        }
    }

    private record Match<T>(Count<T> count, Match<T> next) {}
}
