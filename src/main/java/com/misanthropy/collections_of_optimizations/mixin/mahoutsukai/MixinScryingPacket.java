package com.misanthropy.collections_of_optimizations.mixin.mahoutsukai;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.ScryingTagBounds;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "stepsword.mahoutsukai.tile.displacement.ScryingMahoujinTileEntity", remap = false)
public abstract class MixinScryingPacket {
    @WrapOperation(
            method = "getUpdatePacket()Lnet/minecraft/network/protocol/game/ClientboundBlockEntityDataPacket;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/Tag;toString()Ljava/lang/String;"),
            require = 0, remap = false
    )
    private String coo$skipScryingText(Tag value, Operation<String> original, @Local(ordinal = 0) String key) {
        if (CoOConfig.mahoutsukaiBoundScryingText && ("ForgeCaps".equals(key) || ScryingTagBounds.fits(value))) {
            return "";
        }
        return original.call(value);
    }
}
