package com.misanthropy.collections_of_optimizations.mixin.modernfix;

import com.misanthropy.collections_of_optimizations.core.CreativeSearchScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class MixinCreativeScreenRepeatSearch implements CreativeSearchScreen {

    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    private EditBox searchBox;

    @Shadow
    private void refreshSearchResults() {
    }

    @Override
    public void coo$repeatSearch() {
        if (this.searchBox != null && !this.searchBox.getValue().isEmpty() && selectedTab.hasSearchBar()) {
            this.refreshSearchResults();
        }
    }
}
