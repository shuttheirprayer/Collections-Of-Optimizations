package com.misanthropy.collections_of_optimizations.core;

import com.google.common.collect.Iterables;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraftforge.entity.PartEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class EntityPresence {

    private static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations");
    private static final boolean VERIFY = Boolean.getBoolean("coo.verifyEntityPresence");
    private static final Class<?> LOOKUP_VIEW = Iterables.unmodifiableIterable(Collections.emptyList()).getClass();

    private final Thread owner = Thread.currentThread();
    private volatile boolean offThreadTracking;
    private boolean spatiallyReliable = true;
    private boolean sawInsertion;
    private EntityClassCounts<Entity> counts;

    public void ambiguousMembership() {
        if (owner != Thread.currentThread()) {
            offThreadTracking = true;
        } else {
            spatiallyReliable = false;
        }
    }

    public void track(EntityAccess entity, int change) {
        if (owner != Thread.currentThread()) {
            offThreadTracking = true;
            return;
        }
        if (counts == null) {
            if (change > 0) sawInsertion = true;
            return;
        }
        if (offThreadTracking || !CoOConfig.vanillaSkipScansWithoutMob) {
            if (counts.reliable()) counts = null;
            return;
        }
        counts.track(entity.getClass(), change);
    }

    public EntityPresence checked(Map<?, ?> visible) {
        if (owner != Thread.currentThread()) {
            return null;
        }
        if (offThreadTracking) {
            counts = null;
            return null;
        }
        if (counts == null) {
            if (!sawInsertion) return null;
            counts = EntityClassCounts.from(visible.values());
        }
        return counts.covers(visible.size()) ? this : null;
    }

    private static EntityPresence index(Level level) {
        if (!CoOConfig.vanillaSkipScansWithoutMob || !(level instanceof Holder holder)) {
            return null;
        }
        return holder.coo$entityPresence();
    }

    private static EntityClassCounts<Entity> counts(Level level) {
        EntityPresence index = index(level);
        return index == null ? null : index.counts;
    }

    private static boolean noneTracked(Level level, Class<?> type) {
        EntityPresence index = index(level);
        return index != null && index.spatiallyReliable && index.counts != null && index.counts.absent(type);
    }

    public static boolean skipTracked(ServerLevel level, Class<?> type) {
        EntityClassCounts<Entity> counts = counts(level);
        if (counts == null || !counts.absent(type)) {
            return false;
        }
        if (VERIFY) {
            for (Entity entity : level.getAllEntities()) {
                if (type.isInstance(entity)) {
                    counts.disable();
                    LOGGER.error("The tracked count missed {} in {}", type.getName(), level.dimension().location());
                    break;
                }
            }
            return false;
        }
        return true;
    }

    public static Iterable<Entity> trackedForLimit(Level level, Class<?> type, int limit, Operation<Iterable<Entity>> original) {
        if (level instanceof ServerLevel server && !server.getServer().isSameThread()) {
            return original.call(level);
        }
        EntityClassCounts<Entity> counts = counts(level);
        if (counts == null) {
            return original.call(level);
        }
        EntityClassCounts.Count<Entity> count = counts.count(type);
        if (count == null) {
            return original.call(level);
        }
        if (!VERIFY && level instanceof ServerLevel && (limit <= 0 || count.fewerThan(limit))) {
            return Collections.emptyList();
        }
        return select(level, counts, count, type, original);
    }

    public static Iterable<Entity> trackedGroup(Level level, ClassValue<Boolean> group, Operation<Iterable<Entity>> original) {
        EntityClassCounts<Entity> counts = counts(level);
        EntityClassCounts.Count<Entity> count = counts == null ? null : counts.count(group);
        return count == null ? original.call(level) : select(level, counts, count, group.getClass(), original);
    }

    private static Iterable<Entity> select(Level level, EntityClassCounts<Entity> counts, EntityClassCounts.Count<Entity> count,
                                            Class<?> type, Operation<Iterable<Entity>> original) {
        List<Entity> cached = count.selected();
        if (!VERIFY && cached != null && level instanceof ServerLevel) {
            return cached;
        }
        Iterable<Entity> source = original.call(level);
        if (source.getClass() != LOOKUP_VIEW) {
            return source;
        }
        if (VERIFY) {
            if (!count.agrees(source)) {
                counts.disable();
                LOGGER.error("The tracked selection of {} disagrees with the entities in {}", type.getName(), level.dimension().location());
            } else if (cached == null) {
                count.collect(source);
            }
            return source;
        }
        return cached != null ? cached : count.collect(source);
    }

    public static boolean none(Level level, Class<?> type) {
        if (!noneTracked(level, type)) {
            return false;
        }
        if (!type.isInterface() && !PartEntity.class.isAssignableFrom(type) && !type.isAssignableFrom(PartEntity.class)) {
            return true;
        }
        for (PartEntity<?> part : level.getPartEntities()) {
            if (type.isInstance(part)) {
                return false;
            }
        }
        return true;
    }

    public static void verify(Level level, Class<?> type, List<?> found) {
        if (VERIFY && !found.isEmpty() && none(level, type)) {
            EntityClassCounts<Entity> counts = counts(level);
            if (counts != null) counts.disable();
            LOGGER.error("The mob count says there is no {} in {}, but a search found {}", type.getName(), level.dimension().location(), found);
        }
    }

    public static boolean skip(Level level, Class<?> type) {
        return !VERIFY && none(level, type);
    }

    static boolean skipGroup(Level level, ClassValue<Boolean> group) {
        if (VERIFY || !level.isClientSide) {
            return false;
        }
        EntityPresence index = index(level);
        if (index == null || !index.spatiallyReliable || index.counts == null) {
            return false;
        }
        EntityClassCounts.Count<Entity> count = index.counts.count(group);
        if (count == null || !count.fewerThan(1)) {
            return false;
        }
        var parts = level.getPartEntities();
        if (!parts.isEmpty()) {
            for (PartEntity<?> part : parts) {
                if (group.get(part.getClass())) return false;
            }
        }
        return true;
    }

    public interface Holder {

        EntityPresence coo$entityPresence();
    }
}
