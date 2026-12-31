package com.misanthropy.collections_of_optimizations.mixin.naturesaura;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Pseudo
@Mixin(targets = "net.llenzzz.covenant_of_the_seven.gui.AuraContainerOverlay", remap = false)
public abstract class MixinCovenantAuraIcons {
    @Unique private static Map<?, ?> coo$icons;

    @ModifyExpressionValue(
            method = "getShowingEffects",
            at = @At(value = "INVOKE", target = "Ljava/lang/reflect/Field;get(Ljava/lang/Object;)Ljava/lang/Object;"),
            require = 0, remap = false
    )
    private static Object coo$rememberField(Object value) {
        if (CoOConfig.naturesauraSkipHiddenHudLookups && value instanceof Map<?, ?> icons) {
            coo$icons = icons;
        }
        return value;
    }

    @WrapMethod(method = "getShowingEffects", require = 0)
    private static Map<?, ?> coo$liveIcons(Operation<Map<?, ?>> original) {
        return CoOConfig.naturesauraSkipHiddenHudLookups && coo$icons != null ? coo$icons : original.call();
    }
}
