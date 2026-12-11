package com.misanthropy.collections_of_optimizations.mixin.soulsweapons;

import com.google.common.collect.MapMaker;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.server.level.ServerPlayer;
import net.soulsweaponry.entitydata.PostureData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = PostureData.class, remap = false)
public abstract class MixinPostureDataMaxSync {

    @Unique
    private static final Map<ServerPlayer, Integer> coo$lastSentMax = new MapMaker().weakKeys().makeMap();

    @Inject(method = "syncMaxPosture", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$sendOnChange(int maxPosture, ServerPlayer player, CallbackInfo ci) {
        Integer last = coo$lastSentMax.put(player, maxPosture);
        if (last != null && last == maxPosture && CoOConfig.soulsweaponsSendBarsOnChange) {
            ci.cancel();
        }
    }
}
