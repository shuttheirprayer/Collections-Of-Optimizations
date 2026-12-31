package com.misanthropy.collections_of_optimizations.mixin.patchouli;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.PatchouliBookWorker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.client.base.ClientAdvancements;
import vazkii.patchouli.client.book.ClientBookRegistry;

@Mixin(value = ClientAdvancements.class, remap = false)
public abstract class MixinPatchouliClientAdvancements {

    @WrapOperation(method = "onClientPacket", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/ClientBookRegistry;reload()V"), require = 0)
    private static void coo$buildBooksOnWorker(ClientBookRegistry registry, Operation<Void> original) {
        if (!CoOConfig.patchouliPrepareBooks || !PatchouliBookWorker.begin()) {
            original.call(registry);
        }
    }

    @WrapOperation(method = "onClientPacket", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/ClientBookRegistry;reloadLocks(Z)V"), require = 0)
    private static void coo$waitForBooks(ClientBookRegistry registry, boolean suppressToasts, Operation<Void> original) {
        if (!PatchouliBookWorker.isPending()) {
            original.call(registry, suppressToasts);
        }
    }

    @Inject(method = "playerLogout", at = @At("HEAD"), require = 0)
    private static void coo$dropBooksOnLogout(CallbackInfo ci) {
        PatchouliBookWorker.cancel();
    }
}
