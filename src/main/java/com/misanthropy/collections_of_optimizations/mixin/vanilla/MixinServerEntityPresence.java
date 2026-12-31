package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.misanthropy.collections_of_optimizations.core.EntityPresence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
public abstract class MixinServerEntityPresence {

    @Unique
    private EntityPresence.Holder coo$level;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void coo$keepLevel(ServerLevel level, CallbackInfo ci) {
        this.coo$level = (EntityPresence.Holder) level;
    }

    @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
    private void coo$countIn(Entity entity, CallbackInfo ci) {
        this.coo$level.coo$entityPresence().track(entity, 1);
    }

    @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("RETURN"))
    private void coo$countOut(Entity entity, CallbackInfo ci) {
        this.coo$level.coo$entityPresence().track(entity, -1);
    }
}
