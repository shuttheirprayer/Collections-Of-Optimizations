package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.ticks.TickPriority;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TickPriority.class)
public abstract class MixinDirectTickPriority {
    @Inject(method = "byValue", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$byPriority(int value, CallbackInfoReturnable<TickPriority> cir) {
        if (!CoOConfig.vanillaDirectTickPriority) return;
        cir.setReturnValue(switch (value) {
            case -2 -> TickPriority.VERY_HIGH;
            case -1 -> TickPriority.HIGH;
            case 0 -> TickPriority.NORMAL;
            case 1 -> TickPriority.LOW;
            case 2 -> TickPriority.VERY_LOW;
            default -> value < 0 ? TickPriority.EXTREMELY_HIGH : TickPriority.EXTREMELY_LOW;
        });
    }
}
