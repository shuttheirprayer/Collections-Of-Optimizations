package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.NbtFastLoad;
import io.netty.buffer.ByteBufInputStream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.DataInput;
import java.io.IOException;

@Mixin(targets = "net.minecraft.nbt.StringTag$1", remap = false)
public abstract class MixinPacketStringTag {
    @WrapOperation(
            method = {
                    "load(Ljava/io/DataInput;ILnet/minecraft/nbt/NbtAccounter;)Lnet/minecraft/nbt/StringTag;",
                    "m_7300_(Ljava/io/DataInput;ILnet/minecraft/nbt/NbtAccounter;)Lnet/minecraft/nbt/StringTag;"
            },
            at = @At(value = "INVOKE", target = "Ljava/io/DataInput;readUTF()Ljava/lang/String;"),
            remap = false, require = 0
    )
    private String coo$decodePacketValue(DataInput input, Operation<String> original) throws IOException {
        if (CoOConfig.vanillaReusePacketStringBuffer && input.getClass() == ByteBufInputStream.class) {
            return NbtFastLoad.readPacketString((ByteBufInputStream) input);
        }
        return original.call(input);
    }
}
