package com.misanthropy.collections_of_optimizations.mixin.geckolib;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.GeckoFastCube;
import com.misanthropy.collections_of_optimizations.core.GeckoFlatFace;
import com.misanthropy.collections_of_optimizations.core.GeckoGlowMask;
import com.misanthropy.collections_of_optimizations.core.GeckoScratch;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.util.RenderUtils;

@Mixin(value = GeoRenderer.class, remap = false)
public interface MixinGeoRenderer {

    @Overwrite(remap = false)
    default void renderCube(PoseStack poseStack, GeoCube cube, VertexConsumer buffer, int packedLight, int packedOverlay,
                            float red, float green, float blue, float alpha) {
        boolean renderThread = Minecraft.getInstance().isSameThread();
        int litQuads = renderThread ? GeckoGlowMask.litQuads(cube) : GeckoGlowMask.ALL_QUADS;
        if (litQuads == 0) {
            return;
        }
        RenderUtils.translateToPivotPoint(poseStack, cube);
        RenderUtils.rotateMatrixAroundCube(poseStack, cube);
        RenderUtils.translateAwayFromPivotPoint(poseStack, cube);
        Matrix3f normalisedPoseState = poseStack.last().normal();
        Matrix4f poseState = poseStack.last().pose();

        if (CoOConfig.geckolibFastCubeWrite && renderThread
                && GeckoFastCube.tryRender(this, cube, poseState, normalisedPoseState, buffer, packedLight, packedOverlay, red, green, blue, alpha, litQuads)) {
            return;
        }

        GeoQuad[] quads = cube.quads();
        for (int i = 0; i < quads.length; i++) {
            GeoQuad quad = quads[i];
            if (quad == null || (litQuads >>> i & 1) == 0) {
                continue;
            }
            Vector3f normal = normalisedPoseState.transform(new Vector3f(quad.normal()));
            GeckoFlatFace.faceCamera(cube, quad, poseState, normal);
            createVerticesOfQuad(quad, poseState, normal, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }

    @Overwrite(remap = false)
    default void createVerticesOfQuad(GeoQuad quad, Matrix4f poseState, Vector3f normal, VertexConsumer buffer,
                                      int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        boolean reusable = CoOConfig.geckolibReuseRenderVectors && Minecraft.getInstance().isSameThread();
        Vector3f transformed = GeckoScratch.position(reusable);

        for (GeoVertex vertex : quad.vertices()) {
            vertex.position().mulPosition(poseState, transformed);
            buffer.vertex(transformed.x(), transformed.y(), transformed.z(), red, green, blue, alpha,
                    vertex.texU(), vertex.texV(), packedOverlay, packedLight, normal.x(), normal.y(), normal.z());
        }
    }
}
