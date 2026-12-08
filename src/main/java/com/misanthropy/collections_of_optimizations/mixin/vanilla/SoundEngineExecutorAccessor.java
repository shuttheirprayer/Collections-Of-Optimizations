package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundEngineExecutor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SoundEngine.class)
public interface SoundEngineExecutorAccessor {

    @Accessor("executor")
    SoundEngineExecutor coo$executor();
}
