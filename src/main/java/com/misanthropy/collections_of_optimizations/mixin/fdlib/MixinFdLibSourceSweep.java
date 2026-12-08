package com.misanthropy.collections_of_optimizations.mixin.fdlib;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.mixin.vanilla.SoundEngineExecutorAccessor;
import com.misanthropy.collections_of_optimizations.mixin.vanilla.SoundManagerEngineAccessor;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundEngineExecutor;
import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ConcurrentHashMap;

@Mixin(targets = "com.finderfeed.fdlib.systems.music.FDMusicSystem$StreamingSourcesBufferLengthCache", remap = false)
public abstract class MixinFdLibSourceSweep {

    @Shadow
    @Final
    public static ConcurrentHashMap<Integer, Float> sourceToProcessedBufferSecondLength;

    @Unique
    private static long coo$nextSweep;

    @Shadow
    public static void deleteFinishedSources(TickEvent.RenderTickEvent event) {
        throw new AssertionError();
    }

    @Inject(method = "deleteFinishedSources", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$sweepOnSoundThread(TickEvent.RenderTickEvent event, CallbackInfo ci) {
        if (!CoOConfig.fdlibSweepSourcesOnSoundThread || event.phase != TickEvent.Phase.END) {
            return;
        }
        SoundEngineExecutor executor = ((SoundEngineExecutorAccessor) ((SoundManagerEngineAccessor) Minecraft.getInstance().getSoundManager()).coo$soundEngine()).coo$executor();
        if (executor.isSameThread()) {
            return;
        }
        ci.cancel();
        long now = Util.getMillis();
        if (now < coo$nextSweep || sourceToProcessedBufferSecondLength.isEmpty()) {
            return;
        }
        coo$nextSweep = now + 250L;
        executor.execute(() -> deleteFinishedSources(event));
    }
}
