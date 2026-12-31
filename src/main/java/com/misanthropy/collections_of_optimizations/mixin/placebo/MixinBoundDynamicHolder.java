package com.misanthropy.collections_of_optimizations.mixin.placebo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = DynamicHolder.class, remap = false)
public abstract class MixinBoundDynamicHolder {

    @Shadow protected Object value;

    @WrapMethod(method = "get()Ljava/lang/Object;", require = 0)
    private Object coo$readBoundValue(Operation<Object> original) {
        Object current = this.value;
        if (current != null && CoOConfig.placeboReadBoundHolder && ((Object) this).getClass() == DynamicHolder.class) {
            return current;
        }
        return original.call();
    }
}
