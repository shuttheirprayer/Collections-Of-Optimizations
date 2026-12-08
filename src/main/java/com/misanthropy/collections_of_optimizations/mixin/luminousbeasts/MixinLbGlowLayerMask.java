package com.misanthropy.collections_of_optimizations.mixin.luminousbeasts;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.GeckoGlowMask;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;

@Pseudo
@Mixin(targets = {
        "net.mcreator.luminousbeasts.entity.layer.AlbinoMothLayer",
        "net.mcreator.luminousbeasts.entity.layer.AridYetiLayer",
        "net.mcreator.luminousbeasts.entity.layer.BasaltExecutionerLayer",
        "net.mcreator.luminousbeasts.entity.layer.BoggedBoneStalkerLayer",
        "net.mcreator.luminousbeasts.entity.layer.BoggedShadowLayer",
        "net.mcreator.luminousbeasts.entity.layer.BoneStalkerLayer",
        "net.mcreator.luminousbeasts.entity.layer.CherryTreeEntLayer",
        "net.mcreator.luminousbeasts.entity.layer.CoralSeaViperLayer",
        "net.mcreator.luminousbeasts.entity.layer.EmberLayer",
        "net.mcreator.luminousbeasts.entity.layer.FrigidGatorLayer",
        "net.mcreator.luminousbeasts.entity.layer.GildedEntLayer",
        "net.mcreator.luminousbeasts.entity.layer.HorselessHeadsmanLayer",
        "net.mcreator.luminousbeasts.entity.layer.LuminousMothLayer",
        "net.mcreator.luminousbeasts.entity.layer.MummyLayer",
        "net.mcreator.luminousbeasts.entity.layer.PumpkinMinionLayer",
        "net.mcreator.luminousbeasts.entity.layer.RedMummyLayer",
        "net.mcreator.luminousbeasts.entity.layer.ScarecrowMinionLayer",
        "net.mcreator.luminousbeasts.entity.layer.SeaViperLayer",
        "net.mcreator.luminousbeasts.entity.layer.SoulEmberLayer",
        "net.mcreator.luminousbeasts.entity.layer.SoulFurnaceLayer",
        "net.mcreator.luminousbeasts.entity.layer.TheFurnaceLayer",
        "net.mcreator.luminousbeasts.entity.layer.TheScarecrowLayer",
        "net.mcreator.luminousbeasts.entity.layer.TreeEntLayer",
        "net.mcreator.luminousbeasts.entity.layer.VileGatorLayer",
        "net.mcreator.luminousbeasts.entity.layer.WitchDoctorLayer",
        "net.mcreator.luminousbeasts.entity.layer.WoodlandWitchDoctorLayer",
        "net.mcreator.luminousbeasts.entity.layer.YetiLayer"
}, remap = false)
public abstract class MixinLbGlowLayerMask {

    @WrapOperation(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lsoftware/bernie/geckolib/renderer/GeoRenderer;reRender(Lsoftware/bernie/geckolib/cache/object/BakedGeoModel;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lsoftware/bernie/geckolib/core/animatable/GeoAnimatable;Lnet/minecraft/client/renderer/RenderType;Lcom/mojang/blaze3d/vertex/VertexConsumer;FIIFFFF)V"
            ),
            require = 0
    )
    private void coo$skipDarkGlowQuads(GeoRenderer<?> renderer, BakedGeoModel model, PoseStack poseStack, MultiBufferSource bufferSource,
                                       GeoAnimatable animatable, RenderType renderType, VertexConsumer buffer, float partialTick,
                                       int packedLight, int packedOverlay, float red, float green, float blue, float alpha,
                                       Operation<Void> original) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!CoOConfig.luminousbeastsCullDarkGlowQuads || !minecraft.isSameThread() || minecraft.player == null
                || !(animatable instanceof Entity entity) || entity.isInvisibleTo(minecraft.player)) {
            original.call(renderer, model, poseStack, bufferSource, animatable, renderType, buffer, partialTick,
                    packedLight, packedOverlay, red, green, blue, alpha);
            return;
        }
        GeckoGlowMask previous = GeckoGlowMask.begin(renderType, model);
        try {
            original.call(renderer, model, poseStack, bufferSource, animatable, renderType, buffer, partialTick,
                    packedLight, packedOverlay, red, green, blue, alpha);
        } finally {
            GeckoGlowMask.end(previous);
        }
    }
}
