package com.misanthropy.collections_of_optimizations.mixin.immersiveengineering;

import blusunrize.immersiveengineering.api.excavator.MineralVein;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(value = MineralVein.class, remap = false)
public abstract class MixinMineralVeinNames {

    @Unique
    private static final Map<ResourceLocation, ResourceLocation> coo$names = new ConcurrentHashMap<>();

    @ModifyExpressionValue(method = "readFromNBT", at = @At(value = "NEW", target = "(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"), require = 0)
    private static ResourceLocation coo$shareName(ResourceLocation name) {
        if (!CoOConfig.immersiveEngineeringVeinGrid) {
            return name;
        }
        ResourceLocation known = coo$names.putIfAbsent(name, name);
        return known == null ? name : known;
    }
}
