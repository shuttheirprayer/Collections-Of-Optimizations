package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.core.PackedPixels;
import com.misanthropy.collections_of_optimizations.core.PixelPacker;
import com.mojang.blaze3d.platform.NativeImage;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.invoke.VarHandle;

@Mixin(NativeImage.class)
public abstract class MixinNativeImagePacked implements PackedPixels {

    @Shadow
    private long pixels;
    @Shadow
    @Final
    private long size;
    @Shadow
    @Final
    @Mutable
    private boolean useStbFree;

    @Unique
    private byte[] coo$packed;
    @Unique
    private boolean coo$packedStb;
    @Unique
    private int coo$checksum;
    @Unique
    private boolean coo$packedOnce;

    @Redirect(method = {"checkAllocated", "getPixelRGBA", "setPixelRGBA", "mappedCopy", "applyToAllPixels", "getPixelsRGBA", "setPixelLuminance",
            "getRedOrLuminance", "getGreenOrLuminance", "getBlueOrLuminance", "getLuminanceOrAlpha", "_upload", "downloadTexture", "downloadDepthBuffer",
            "drawPixels", "copyFromFont", "writeToChannel", "copyFrom", "flipY", "resizeSubRectTo", "untrack"},
            at = @At(value = "FIELD", target = "Lcom/mojang/blaze3d/platform/NativeImage;pixels:J", opcode = 180))
    private long coo$address(NativeImage image) {
        long address = ((MixinNativeImagePacked) (Object) image).pixels;
        return address != 0L ? address : ((MixinNativeImagePacked) (Object) image).coo$unpack();
    }

    @Unique
    private synchronized long coo$unpack() {
        byte[] packed = coo$packed;
        if (pixels != 0L || packed == null) {
            return pixels;
        }
        long address = MemoryUtil.nmemAllocChecked(size);
        if (!PixelPacker.inflate(packed, address, (int) size)) {
            MemoryUtil.nmemFree(address);
            throw new IllegalStateException("Packed image could not be read again");
        }
        useStbFree = false;
        coo$packed = null;
        VarHandle.releaseFence();
        pixels = address;
        PixelPacker.readAgain(size);
        return address;
    }

    @Override
    public synchronized long coo$pack() {
        long address = pixels;
        if (address == 0L || coo$packedOnce || size > PixelPacker.LARGEST) {
            return 0L;
        }
        int checksum = PixelPacker.checksum(address, (int) size);
        byte[] packed = PixelPacker.deflate(address, (int) size, checksum);
        if (packed == null) {
            return 0L;
        }
        coo$checksum = checksum;
        coo$packedStb = useStbFree;
        coo$packed = packed;
        coo$packedOnce = true;
        VarHandle.releaseFence();
        pixels = 0L;
        return address;
    }

    @Override
    public synchronized int coo$packedLength() {
        return coo$packed == null ? 0 : coo$packed.length;
    }

    @Override
    public synchronized boolean coo$release(long address) {
        if (coo$packed != null && PixelPacker.checksum(address, (int) size) != coo$checksum) {
            useStbFree = coo$packedStb;
            coo$packed = null;
            VarHandle.releaseFence();
            pixels = address;
            return false;
        }
        PixelPacker.free(address, coo$packedStb);
        return true;
    }

    @WrapMethod(method = "close")
    private void coo$closePacked(Operation<Void> original) {
        synchronized (this) {
            coo$packed = null;
            original.call();
        }
    }
}
