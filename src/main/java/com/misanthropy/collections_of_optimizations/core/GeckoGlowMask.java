package com.misanthropy.collections_of_optimizations.core;

import com.misanthropy.collections_of_optimizations.mixin.vanilla.CompositeRenderTypeAccessor;
import com.misanthropy.collections_of_optimizations.mixin.vanilla.RenderTypeCompositeStateAccessor;
import com.misanthropy.collections_of_optimizations.mixin.vanilla.SimpleTextureAccessor;
import com.misanthropy.collections_of_optimizations.mixin.vanilla.TextureStateShardAccessor;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.fml.ModList;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;

public final class GeckoGlowMask {

    public static final int ALL_QUADS = -1;

    private static final int MODELS_PER_TEXTURE = 8;
    private static final int MAX_PIXELS = 1 << 22;
    private static final String[] EYES_SHADER_FILES = {"shaders/core/rendertype_eyes.json", "shaders/core/rendertype_eyes.vsh",
            "shaders/core/rendertype_eyes.fsh", "shaders/include/fog.glsl"};
    private static final boolean ETF_LOADED = ModList.get().isLoaded("entity_texture_features");
    private static final Texture UNUSABLE = new Texture(null, null, null, 0, 0, new int[0]);
    private static final IdentityHashMap<RenderType, Texture> BY_TYPE = new IdentityHashMap<>();

    private static GeckoGlowMask active;

    private final IdentityHashMap<GeoCube, Integer> litQuads = new IdentityHashMap<>();
    private final IdentityHashMap<GeoBone, GeoBone[]> darkSubtrees = new IdentityHashMap<>();

    private GeckoGlowMask() {
    }

    public static GeckoGlowMask begin(RenderType type, BakedGeoModel model) {
        GeckoGlowMask previous = active;
        active = IrisState.shaderPackInUse() ? null : forType(type, model);
        return previous;
    }

    public static void end(GeckoGlowMask previous) {
        active = previous;
    }

    public static void clear() {
        BY_TYPE.clear();
        active = null;
    }

    public static int litQuads(GeoCube cube) {
        GeckoGlowMask mask = active;
        if (mask == null) {
            return ALL_QUADS;
        }
        Integer bits = mask.litQuads.get(cube);
        return bits == null ? ALL_QUADS : bits;
    }

    public static boolean skipsBone(GeoBone bone) {
        GeckoGlowMask mask = active;
        if (mask == null) {
            return false;
        }
        GeoBone[] subtree = mask.darkSubtrees.get(bone);
        if (subtree == null) {
            return false;
        }
        for (GeoBone member : subtree) {
            if (member.isTrackingMatrices()) {
                return false;
            }
        }
        return true;
    }

    private static GeckoGlowMask forType(RenderType type, BakedGeoModel model) {
        if (model == null) {
            return null;
        }
        Texture texture = BY_TYPE.get(type);
        if (texture != null && texture != UNUSABLE && !texture.current()) {
            BY_TYPE.remove(type);
            texture = null;
        }
        if (texture == null) {
            texture = load(type);
            if (texture == null) {
                return null;
            }
            BY_TYPE.put(type, texture);
        }
        return texture == UNUSABLE ? null : texture.forModel(model);
    }

    private static Texture load(RenderType type) {
        if (!(type instanceof CompositeRenderTypeAccessor composite)) {
            return UNUSABLE;
        }
        ResourceLocation location = null;
        for (RenderStateShard shard : ((RenderTypeCompositeStateAccessor) (Object) composite.coo$state()).coo$states()) {
            if (shard instanceof RenderStateShard.TextureStateShard textureShard) {
                location = ((TextureStateShardAccessor) textureShard).coo$texture().orElse(null);
                break;
            }
        }
        if (location == null || type != RenderType.eyes(location)) {
            return UNUSABLE;
        }
        Minecraft minecraft = Minecraft.getInstance();
        AbstractTexture uploaded = minecraft.getTextureManager().getTexture(location, null);
        if (uploaded == null) {
            return null;
        }
        if (uploaded.getClass() != SimpleTexture.class || !location.equals(((SimpleTextureAccessor) uploaded).coo$location())) {
            return UNUSABLE;
        }
        ResourceManager resources = minecraft.getResourceManager();
        for (String file : EYES_SHADER_FILES) {
            Optional<Resource> shader = resources.getResource(new ResourceLocation(file));
            if (shader.isEmpty() || !"vanilla".equals(shader.get().sourcePackId())) {
                return UNUSABLE;
            }
        }
        if (resources.getResource(location.withSuffix(".mcmeta")).isPresent()) {
            return UNUSABLE;
        }
        Object etfManager = ETF_LOADED ? EtfPlainTexture.manager() : null;
        if (ETF_LOADED && !EtfPlainTexture.plain(location)) {
            return UNUSABLE;
        }
        Optional<Resource> resource = resources.getResource(location);
        if (resource.isEmpty()) {
            return UNUSABLE;
        }
        try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
            int width = image.getWidth();
            int height = image.getHeight();
            if (width <= 0 || height <= 0 || (long) width * height > MAX_PIXELS) {
                return UNUSABLE;
            }
            int stride = width + 1;
            int[] sums = new int[stride * (height + 1)];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int lit = image.getPixelRGBA(x, y) != 0 ? 1 : 0;
                    sums[(y + 1) * stride + x + 1] = lit + sums[y * stride + x + 1] + sums[(y + 1) * stride + x] - sums[y * stride + x];
                }
            }
            return new Texture(location, uploaded, etfManager, width, height, sums);
        } catch (IOException | RuntimeException exception) {
            return UNUSABLE;
        }
    }

    private static final class Texture {

        private final ResourceLocation location;
        private final AbstractTexture uploaded;
        private final Object etfManager;
        private final int width;
        private final int height;
        private final int[] litSums;
        private final IdentityHashMap<BakedGeoModel, GeckoGlowMask> models = new IdentityHashMap<>();

        private Texture(ResourceLocation location, AbstractTexture uploaded, Object etfManager, int width, int height, int[] litSums) {
            this.location = location;
            this.uploaded = uploaded;
            this.etfManager = etfManager;
            this.width = width;
            this.height = height;
            this.litSums = litSums;
        }

        private boolean current() {
            if (Minecraft.getInstance().getTextureManager().getTexture(this.location, null) != this.uploaded) {
                return false;
            }
            return !ETF_LOADED || EtfPlainTexture.manager() == this.etfManager;
        }

        private GeckoGlowMask forModel(BakedGeoModel model) {
            GeckoGlowMask mask = this.models.get(model);
            if (mask == null) {
                if (this.models.size() >= MODELS_PER_TEXTURE) {
                    this.models.clear();
                }
                mask = new GeckoGlowMask();
                List<GeoBone> subtree = new ArrayList<>();
                for (GeoBone bone : model.topLevelBones()) {
                    this.scan(mask, bone, subtree);
                }
                this.models.put(model, mask);
            }
            return mask;
        }

        private boolean scan(GeckoGlowMask mask, GeoBone bone, List<GeoBone> subtree) {
            int start = subtree.size();
            subtree.add(bone);
            boolean lit = false;
            for (GeoCube cube : bone.getCubes()) {
                int bits = this.cubeBits(cube);
                mask.litQuads.put(cube, bits);
                lit |= bits != 0;
            }
            for (GeoBone child : bone.getChildBones()) {
                lit |= this.scan(mask, child, subtree);
            }
            if (!lit) {
                mask.darkSubtrees.put(bone, subtree.subList(start, subtree.size()).toArray(new GeoBone[0]));
            }
            return lit;
        }

        private int cubeBits(GeoCube cube) {
            GeoQuad[] quads = cube.quads();
            if (quads.length > 31) {
                return ALL_QUADS;
            }
            int lit = 0;
            for (int i = 0; i < quads.length; i++) {
                GeoQuad quad = quads[i];
                if (quad != null && this.lit(quad)) {
                    lit |= 1 << i;
                }
            }
            return lit;
        }

        private boolean lit(GeoQuad quad) {
            GeoVertex[] vertices = quad.vertices();
            if (vertices.length == 0) {
                return true;
            }
            float minU = Float.POSITIVE_INFINITY;
            float maxU = Float.NEGATIVE_INFINITY;
            float minV = Float.POSITIVE_INFINITY;
            float maxV = Float.NEGATIVE_INFINITY;
            for (GeoVertex vertex : vertices) {
                minU = Math.min(minU, vertex.texU());
                maxU = Math.max(maxU, vertex.texU());
                minV = Math.min(minV, vertex.texV());
                maxV = Math.max(maxV, vertex.texV());
            }
            if (!(minU >= 0.0F && maxU <= 1.0F && minV >= 0.0F && maxV <= 1.0F)) {
                return true;
            }
            int x0 = Math.max(0, (int) Math.floor(minU * this.width) - 1);
            int x1 = Math.min(this.width, (int) Math.ceil(maxU * this.width) + 1);
            int y0 = Math.max(0, (int) Math.floor(minV * this.height) - 1);
            int y1 = Math.min(this.height, (int) Math.ceil(maxV * this.height) + 1);
            if (this.count(x0, y0, x1, y1) > 0) {
                return true;
            }
            if (x0 == 0 && this.count(this.width - 1, 0, this.width, this.height) > 0) {
                return true;
            }
            if (x1 == this.width && this.count(0, 0, 1, this.height) > 0) {
                return true;
            }
            if (y0 == 0 && this.count(0, this.height - 1, this.width, this.height) > 0) {
                return true;
            }
            return y1 == this.height && this.count(0, 0, this.width, 1) > 0;
        }

        private int count(int x0, int y0, int x1, int y1) {
            int stride = this.width + 1;
            int[] sums = this.litSums;
            return sums[y1 * stride + x1] - sums[y0 * stride + x1] - sums[y1 * stride + x0] + sums[y0 * stride + x0];
        }
    }
}
