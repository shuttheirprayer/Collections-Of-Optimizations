package com.misanthropy.collections_of_optimizations.core;

public final class GoetyTrailTypes {
    private GoetyTrailTypes() {}

    public static final ClassValue<Boolean> OWNERS = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            switch (type.getName()) {
                case "com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet",
                        "com.k1sak1.goetyawaken.common.entities.ally.Sprites",
                        "com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye",
                        "com.k1sak1.goetyawaken.common.entities.projectiles.ExplosiveArrow",
                        "com.k1sak1.goetyawaken.common.entities.projectiles.FireRainArrow",
                        "com.k1sak1.goetyawaken.common.entities.projectiles.GiantGhastFireball",
                        "com.k1sak1.goetyawaken.common.entities.projectiles.ModSwordProjectile",
                        "com.k1sak1.goetyawaken.common.entities.projectiles.NamelessBolt",
                        "com.k1sak1.goetyawaken.common.entities.projectiles.TrackingFireball",
                        "com.k1sak1.goetyawaken.common.entities.projectiles.WitchLargeBrew" -> {
                    return true;
                }
            }
            Class<?> parent = type.getSuperclass();
            if (parent != null && get(parent)) return true;
            for (Class<?> contract : type.getInterfaces()) {
                if (get(contract)) return true;
            }
            return false;
        }
    };
}
