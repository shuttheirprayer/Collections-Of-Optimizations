package com.misanthropy.collections_of_optimizations.mixin.soulsweapons;

import com.google.common.collect.MapMaker;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.server.level.ServerPlayer;
import net.soulsweaponry.entitydata.TargetPostureData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

@Mixin(value = TargetPostureData.class, remap = false)
public abstract class MixinTargetPostureDataSync {

    @Unique
    private static final Map<ServerPlayer, List<Object>> coo$lastSent = new MapMaker().weakKeys().makeMap();

    @Inject(method = "syncData", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$sendOnChange(int posture, String name, int maxPosture, ServerPlayer player, CallbackInfo ci) {
        List<Object> values = List.of(posture, name, maxPosture);
        if (values.equals(coo$lastSent.put(player, values)) && CoOConfig.soulsweaponsSendBarsOnChange) {
            ci.cancel();
        }
    }
}
