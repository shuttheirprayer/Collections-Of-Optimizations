package com.misanthropy.collections_of_optimizations.mixin.terracurio;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.confluence.mod.client.handler.GravitationHandler;
import org.confluence.mod.util.IEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class MixinTerraCurioGravityEntity {

    @Shadow
    public boolean verticalCollision;

    @Shadow
    protected abstract BlockPos getOnPos(float yOffset);

    @ModifyReturnValue(method = "getEyeHeight()F", at = @At("RETURN"))
    private float coo$gravityEyeHeight(float original) {
        if ((Object) this instanceof LocalPlayer player && GravitationHandler.isShouldRot()) {
            return player.getDimensions(player.getPose()).height * 0.15F;
        }
        return original;
    }

    @ModifyVariable(method = "setOnGroundWithKnownMovement(ZLnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), argsOnly = true)
    private boolean coo$gravityGround(boolean onGround) {
        if (onGround) {
            return true;
        }
        return this.verticalCollision && (Object) this instanceof LocalPlayer && GravitationHandler.isShouldRot();
    }

    @ModifyReturnValue(method = "getOnPosLegacy", at = @At("RETURN"))
    private BlockPos coo$gravityOnPos(BlockPos original) {
        if (!((Object) this instanceof Player player)) {
            return original;
        }
        boolean rotated = player.isLocalPlayer() ? GravitationHandler.isShouldRot() : ((IEntity) player).c$isShouldRot();
        return rotated ? this.getOnPos(-2.2F) : original;
    }
}
