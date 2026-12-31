package com.misanthropy.collections_of_optimizations.mixin.sanguinenetworks;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "com.luna.sanguine_networks.block.entity.VSBlockEntity", remap = false)
public abstract class MixinSacrificerEnergy {
    @Shadow public abstract ItemStack getModelStack();

    @WrapOperation(method = "tick", at = @At(value = "FIELD", ordinal = 0,
            target = "Lcom/luna/sanguine_networks/util/Pair;first:Ljava/lang/Object;"), require = 0)
    private Object coo$rememberEnergy(@Coerce Object pair, Operation<Object> original, @Share("energy") LocalRef<Integer> energy) {
        if (CoOConfig.sanguinenetworksCacheTickStats && pair instanceof MixinModelPair model) {
            var key = ForgeRegistries.ITEMS.getKey(getModelStack().getItem());
            if (key != null && key.getNamespace().equals("hostilenetworks") && key.getPath().equals("data_model")) {
                energy.set((Integer) model.coo$second());
            }
        }
        return original.call(pair);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/luna/sanguine_networks/block/entity/VSBlockEntity;getRFTick()I"), require = 0)
    private int coo$readEnergy(@Coerce Object self, Operation<Integer> original, @Share("energy") LocalRef<Integer> energy) {
        Integer cached = energy.get();
        return cached != null ? cached : original.call(self);
    }
}
