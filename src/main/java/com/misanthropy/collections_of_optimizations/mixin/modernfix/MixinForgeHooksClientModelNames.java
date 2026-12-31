package com.misanthropy.collections_of_optimizations.mixin.modernfix;

import com.misanthropy.collections_of_optimizations.core.BakeNames;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ForgeHooksClient.class, remap = false)
public abstract class MixinForgeHooksClientModelNames {

    @Inject(method = {"onModifyBakingResult", "onModelBake"}, at = @At("RETURN"), require = 0)
    private static void coo$letGoOfModelNames(CallbackInfo ci) {
        BakeNames.eventDone();
    }
}
