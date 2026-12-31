package com.misanthropy.collections_of_optimizations.mixin.tonsofenchants;

import com.deltajay.tonsofenchants.enchantments.Enchantments.Frostbite;
import com.deltajay.tonsofenchants.util.PU;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.mixin.vanilla.EntityPersistentDataAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(value = Frostbite.class, remap = false)
public abstract class MixinFrostbite {

    @Inject(
            method = "doWhenFrostbit",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            expect = 0
    )
    private static void coo$skipClientFrostbiteScan(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (CoOConfig.tonsofenchantsFrostbiteSkipClient && event.player.level().isClientSide) {
            ci.cancel();
        }
    }

    @WrapOperation(
            method = "doWhenFrostbit",
            at = @At(value = "INVOKE", target = "Lcom/deltajay/tonsofenchants/util/PU;doForEachEntity(Lnet/minecraft/world/entity/LivingEntity;IILjava/util/function/Consumer;)V"),
            remap = false,
            require = 0
    )
    private static void coo$collectFrostbitten(LivingEntity player, int radius, int yRadius, Consumer<Entity> action,
                                               Operation<Void> original) {
        if (!CoOConfig.tonsofenchantsFilterFrostbiteScan || player == null) {
            original.call(player, radius, yRadius, action);
            return;
        }
        player.level().getEntities(player, PU.getBoundingBoxAroundPlayer(player.position(), radius, yRadius),
                MixinFrostbite::coo$mayBeFrostbitten).forEach(action);
    }

    @Unique
    private static boolean coo$mayBeFrostbitten(Entity entity) {
        if (!EntitySelector.NO_SPECTATORS.test(entity)) {
            return false;
        }
        if (!(entity instanceof EntityPersistentDataAccessor access)) {
            return true;
        }
        CompoundTag tag = access.coo$persistentData();
        return tag != null && tag.getBoolean("Frostbitten");
    }
}
