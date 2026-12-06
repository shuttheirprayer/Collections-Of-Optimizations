package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.client.model.geom.ModelPart;

public final class EmbeddiumCuboids {
    public static final boolean AVAILABLE = detect();

    private EmbeddiumCuboids() {
    }

    private static boolean detect() {
        try {
            ModelPart.Cube.class.getDeclaredMethod("embeddium$getSimpleCuboid");
            return true;
        } catch (NoSuchMethodException | LinkageError exception) {
            return false;
        }
    }
}
