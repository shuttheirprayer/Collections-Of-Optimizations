package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import com.misanthropy.collections_of_optimizations.core.EarlySwitch;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StateHolder.class)
public abstract class MixinStateHolderEmptyNeighbours<S> {
    @Unique
    private static final boolean coo$SHARE = EarlySwitch.read("vanilla", "shareEmptyStateTables", true);

    @Shadow
    private Table<Property<?>, Comparable<?>, S> neighbours;

    @Inject(method = "populateNeighbours", at = @At("RETURN"), require = 0)
    private void coo$shareEmptyTable(CallbackInfo ci) {
        if (coo$SHARE && neighbours != null && neighbours.isEmpty()) {
            neighbours = ImmutableTable.of();
        }
    }
}
