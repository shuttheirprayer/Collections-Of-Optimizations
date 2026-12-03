package com.misanthropy.collections_of_optimizations.mixin.terracurio;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.confluence.mod.client.handler.GravitationHandler;
import org.confluence.mod.util.IEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class MixinTerraCurioGravityRenderer {

    @ModifyReturnValue(method = "isEntityUpsideDown", at = @At("RETURN"))
    private static boolean coo$gravityUpsideDown(boolean original, LivingEntity living) {
        if (living instanceof LocalPlayer && GravitationHandler.isShouldRot()
                || living instanceof RemotePlayer && ((IEntity) living).c$isShouldRot()) {
            return true;
        }
        return original;
    }
}
