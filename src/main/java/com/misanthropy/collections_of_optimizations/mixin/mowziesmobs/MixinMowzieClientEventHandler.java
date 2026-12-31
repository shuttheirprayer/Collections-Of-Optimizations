package com.misanthropy.collections_of_optimizations.mixin.mowziesmobs;

import com.bobmowzie.mowziesmobs.client.ClientEventHandler;
import com.bobmowzie.mowziesmobs.server.entity.effects.EntityCameraShake;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.CameraShakeScanCache;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = ClientEventHandler.class, remap = false)
public abstract class MixinMowzieClientEventHandler {

    @WrapOperation(
            method = "onSetupCamera",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;",
                    remap = true
            ),
            require = 0
    )
    private List<EntityCameraShake> coo$reuseCameraShakeScan(
            Level level, Class<EntityCameraShake> type, AABB box, Operation<List<EntityCameraShake>> original) {
        if (!CoOConfig.mowziesmobsCacheCameraShakeScan) {
            return original.call(level, type, box);
        }
        return CameraShakeScanCache.getForIteration(level, type, box, original);
    }
}
