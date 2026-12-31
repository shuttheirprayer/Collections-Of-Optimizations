package com.misanthropy.collections_of_optimizations.mixin.enderstorage;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "codechicken.enderstorage.network.TankSynchroniser$TankState", remap = false)
public abstract class MixinSettledTankFluid {

    @Shadow public FluidStack c_liquid;
    @Shadow public FluidStack s_liquid;

    @WrapMethod(method = "update(Z)V", require = 0)
    private void coo$skipSettledFluid(boolean client, Operation<Void> original) {
        if (client && CoOConfig.enderstorageSkipSettledFluid) {
            FluidStack shown = this.c_liquid;
            FluidStack target = this.s_liquid;
            if (shown.getClass() == FluidStack.class && target.getClass() == FluidStack.class
                    && shown.getAmount() == target.getAmount() && shown.isFluidEqual(target)
                    && (!shown.isEmpty() || shown != target && shown.getRawFluid() == Fluids.EMPTY)) {
                return;
            }
        }
        original.call(client);
    }
}
