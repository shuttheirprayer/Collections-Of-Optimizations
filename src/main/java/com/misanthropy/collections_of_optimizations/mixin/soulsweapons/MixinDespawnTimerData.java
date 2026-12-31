package com.misanthropy.collections_of_optimizations.mixin.soulsweapons;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EntityNbtMemo;
import com.misanthropy.collections_of_optimizations.mixin.vanilla.EntityPersistentDataAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.soulsweaponry.entitydata.DespawnTimerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DespawnTimerData.class, remap = false)
public abstract class MixinDespawnTimerData {

    @WrapMethod(method = "getDespawnTicks", require = 0)
    private static int coo$readWithoutWriting(Entity entity, Operation<Integer> original) {
        if (!CoOConfig.soulsweaponsLeanDespawnTimer) {
            return original.call(entity);
        }
        if (entity instanceof Player) {
            return 0;
        }
        CompoundTag data = ((EntityPersistentDataAccessor) entity).coo$persistentData();
        if (data == null) {
            return 0;
        }
        EntityNbtMemo memo = (EntityNbtMemo) entity;
        if (CoOConfig.soulsweaponsRememberNoDespawnTimer && memo.coo$noDespawnTimerTag() == data) {
            return 0;
        }
        int ticks = data.getInt(DespawnTimerData.DESPAWN_ID);
        if (ticks == 0) {
            memo.coo$noDespawnTimerTag(data);
        }
        return ticks;
    }

    @Inject(method = {"addDespawnTicks", "setDespawnTicks"}, at = @At("HEAD"), require = 0)
    private static void coo$forgetNoDespawnTimer(Entity entity, int amount, CallbackInfoReturnable<Integer> cir) {
        ((EntityNbtMemo) entity).coo$noDespawnTimerTag(null);
    }
}
