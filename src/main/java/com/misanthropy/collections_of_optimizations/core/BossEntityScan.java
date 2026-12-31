package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.world.level.Level;

public final class BossEntityScan {

    public static final ClassValue<Boolean> TYPES = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return ModEntityFilter.BOSSES_RISE.compute(type);
        }
    };

    private BossEntityScan() {
    }

    public static boolean absent(Level level) {
        return EntityPresence.skipGroup(level, TYPES);
    }
}
