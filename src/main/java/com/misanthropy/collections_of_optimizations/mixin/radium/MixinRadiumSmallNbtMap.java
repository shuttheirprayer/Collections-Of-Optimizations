package com.misanthropy.collections_of_optimizations.mixin.radium;

import com.bawnorton.mixinsquared.TargetHandler;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = CompoundTag.class, priority = 1500)
public abstract class MixinRadiumSmallNbtMap {

    @TargetHandler(
            mixin = "me.jellysquid.mods.lithium.mixin.alloc.nbt.NbtCompoundMixin",
            name = "useFasterCollection"
    )
    @Redirect(
            method = "@MixinSquared:Handler",
            at = @At(value = "NEW", target = "()Lit/unimi/dsi/fastutil/objects/Object2ObjectOpenHashMap;", remap = false),
            require = 0,
            remap = false
    )
    private static Object2ObjectOpenHashMap<Object, Object> coo$startSmall() {
        return new Object2ObjectOpenHashMap<>(CoOConfig.vanillaNbtMapStartSize);
    }
}
