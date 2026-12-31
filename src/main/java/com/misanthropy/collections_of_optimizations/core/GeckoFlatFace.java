package com.misanthropy.collections_of_optimizations.core;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;

public final class GeckoFlatFace {

    private GeckoFlatFace() {
    }

    public static void faceCamera(GeoCube cube, GeoQuad quad, Matrix4f pose, Vector3f normal) {
        if (cube.size().get(quad.direction().getAxis()) != 0.0D) {
            return;
        }
        Vector3f corner = pose.transformPosition(new Vector3f(quad.vertices()[0].position()));
        boolean facing = RenderSystem.getVertexSorting() == VertexSorting.ORTHOGRAPHIC_Z
                ? normal.z() >= 0.0F
                : normal.dot(corner) <= 0.0F;
        if (!facing) {
            normal.negate();
        }
    }
}
