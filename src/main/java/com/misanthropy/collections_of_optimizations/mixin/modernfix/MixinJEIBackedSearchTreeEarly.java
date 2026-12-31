package com.misanthropy.collections_of_optimizations.mixin.modernfix;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EarlyCreativeSearch;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.embeddedt.modernfix.searchtree.JEIBackedSearchTree;
import org.embeddedt.modernfix.searchtree.JEIRuntimeCapturer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.List;

@Mixin(value = JEIBackedSearchTree.class, remap = false)
public abstract class MixinJEIBackedSearchTreeEarly {

    @Shadow
    @Final
    private boolean filteringByTag;

    @Shadow
    @Final
    private CreativeModeTab filterTab;

    @Inject(method = "searchFallback", at = @At("HEAD"), cancellable = true, require = 0)
    private void coo$namesUntilJeiIsReady(String text, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!CoOConfig.modernfixEarlyCreativeSearch || JEIRuntimeCapturer.runtime().isPresent()) {
            return;
        }
        Collection<ItemStack> stacks = this.filterTab.getSearchTabDisplayItems();
        if (stacks.size() > EarlyCreativeSearch.SMALL_TAB) {
            cir.setReturnValue(EarlyCreativeSearch.search(stacks, text, this.filteringByTag));
        }
    }
}
