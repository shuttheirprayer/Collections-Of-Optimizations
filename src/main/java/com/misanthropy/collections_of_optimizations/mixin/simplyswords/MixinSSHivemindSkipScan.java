package com.misanthropy.collections_of_optimizations.mixin.simplyswords;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.SwarmBeeCount;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.sweenus.simplyswords.world.HivemindSwarmManager", remap = false)
public abstract class MixinSSHivemindSkipScan {

    @Inject(method = "hasActive", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$noBeesNoScan(ServerLevel level, CallbackInfoReturnable<Boolean> cir) {
        if (CoOConfig.simplyswordsSkipSwarmScanWithoutBees && level instanceof SwarmBeeCount count && count.coo$swarmBees() <= 0) {
            cir.setReturnValue(false);
        }
    }
}
