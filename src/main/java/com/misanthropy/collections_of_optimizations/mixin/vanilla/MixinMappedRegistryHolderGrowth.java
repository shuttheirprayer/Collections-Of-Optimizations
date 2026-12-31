package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.mojang.serialization.Lifecycle;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.HolderGrowth;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MappedRegistry.class)
public abstract class MixinMappedRegistryHolderGrowth<T> {
    @Shadow
    @Final
    private ObjectList<Holder.Reference<T>> byId;

    @Inject(method = "registerMapping(ILnet/minecraft/resources/ResourceKey;Ljava/lang/Object;Lcom/mojang/serialization/Lifecycle;)Lnet/minecraft/core/Holder$Reference;",
            at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/objects/ObjectList;size(I)V", remap = false), require = 0)
    private void coo$growGeometrically(int id, ResourceKey<T> key, T value, Lifecycle lifecycle,
                                       CallbackInfoReturnable<Holder.Reference<T>> cir) {
        if (CoOConfig.vanillaGeometricHolderGrowth) {
            HolderGrowth.reserve(byId, id);
        }
    }
}
