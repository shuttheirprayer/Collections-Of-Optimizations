package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.core.NonNullList;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(NonNullList.class)
public abstract class MixinNonNullListFastClear<E> {

    @Shadow
    @Final
    private List<E> list;

    @Shadow
    @Final
    @Nullable
    private E defaultValue;

    @Inject(method = "clear", at = @At("HEAD"), cancellable = true, require = 0)
    private void coo$clearAtOnce(CallbackInfo ci) {
        if (this.defaultValue == null && CoOConfig.vanillaCreativeListFastClear && this.list.getClass() == ArrayList.class) {
            this.list.clear();
            ci.cancel();
        }
    }
}
