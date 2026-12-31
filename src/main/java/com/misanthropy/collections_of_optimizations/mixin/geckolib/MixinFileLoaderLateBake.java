package com.misanthropy.collections_of_optimizations.mixin.geckolib;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.GeckoLateBake;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import software.bernie.geckolib.loading.FileLoader;
import software.bernie.geckolib.loading.object.BakedAnimations;

@Mixin(value = FileLoader.class, remap = false)
public abstract class MixinFileLoaderLateBake {

    @WrapMethod(method = "loadAnimationsFile", require = 0)
    private static BakedAnimations coo$bakeLargeLater(ResourceLocation location, ResourceManager manager, Operation<BakedAnimations> original) {
        return CoOConfig.geckolibBakeLargeAnimationsLater ? GeckoLateBake.load(location, FileLoader.getFileContents(location, manager)) : original.call(location, manager);
    }
}
