package com.misanthropy.collections_of_optimizations.mixin.uniqueaccessories;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.PersistentKeys;
import com.misanthropy.collections_of_optimizations.mixin.vanilla.EntityPersistentDataAccessor;
import net.genzyuro.uniqueaccessories.system.SuspiciousMushroomEvents;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = SuspiciousMushroomEvents.class, remap = false)
public abstract class MixinUASuspiciousMushroom {

    @WrapMethod(method = "onLivingTick", require = 0)
    private static void coo$skipUnsetPersistentData(LivingEvent.LivingTickEvent event, Operation<Void> original) {
        if (CoOConfig.uniqueaccessoriesSkipUnsetPersistentData
                && event.getEntity() instanceof EntityPersistentDataAccessor access
                && PersistentKeys.lacks(access.coo$persistentData(), "ua_sm_regen_until")) {
            return;
        }
        original.call(event);
    }
}
