package com.misanthropy.collections_of_optimizations.mixin.luminousbeasts;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.ModEntityFilter;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "net.mcreator.luminousbeasts.init.EntityAnimationFactory", remap = false)
public abstract class MixinLbAnimationSyncFilter {

    @WrapMethod(method = "onEntityTick", remap = false, require = 0)
    private static void coo$skipForeignEntities(LivingEvent.LivingTickEvent event, Operation<Void> original) {
        if (CoOConfig.luminousbeastsSkipForeignAnimationSync
                && event != null
                && !ModEntityFilter.LUMINOUS_BEASTS.matches(event.getEntity())) {
            return;
        }
        original.call(event);
    }
}
