package com.misanthropy.collections_of_optimizations.mixin.embeddium;

import com.misanthropy.collections_of_optimizations.core.SectionVisibilityMemo;
import me.jellysquid.mods.sodium.client.render.SodiumWorldRenderer;
import me.jellysquid.mods.sodium.client.render.chunk.RenderSectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = SodiumWorldRenderer.class, remap = false)
public abstract class MixinSodiumWorldRendererBoxMemo {

    @Redirect(
            method = "isBoxVisible",
            at = @At(value = "INVOKE", target = "Lme/jellysquid/mods/sodium/client/render/chunk/RenderSectionManager;isSectionVisible(III)Z"),
            require = 0
    )
    private boolean coo$memoSectionVisible(RenderSectionManager manager, int x, int y, int z) {
        return ((SectionVisibilityMemo) manager).coo$isSectionVisibleMemo(x, y, z);
    }
}
