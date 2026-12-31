package com.misanthropy.collections_of_optimizations.mixin.endinglibrary;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EndingLibraryModelPass;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;

@Mixin(value = ItemRenderer.class, priority = 1500)
public abstract class MixinEndingLibraryModelPass {

    @TargetHandler(mixin = "com.mega.endinglib.mixin.ItemRendererMixin", name = "render")
    @WrapMethod(method = "@MixinSquared:Handler", require = 0)
    private void coo$skipIdleModelEvent(ItemStack stack, ItemDisplayContext context, boolean leftHand,
                                        PoseStack pose, MultiBufferSource buffers, int light, int overlay,
                                        BakedModel originalModel, CallbackInfo ci, boolean flag, boolean flag1,
                                        Iterator<?> models, BakedModel model, Iterator<?> types,
                                        RenderType type, VertexConsumer vertices, Operation<Void> original) {
        if (!CoOConfig.endinglibrarySkipIdleModelEvent || !EndingLibraryModelPass.idle(stack, context)) {
            original.call(stack, context, leftHand, pose, buffers, light, overlay, originalModel, ci,
                    flag, flag1, models, model, types, type, vertices);
        }
    }
}
