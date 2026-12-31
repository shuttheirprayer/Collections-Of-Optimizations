package com.misanthropy.collections_of_optimizations.mixin.arsnouveau;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.hollingsworth.arsnouveau.api.perk.PerkInstance;
import com.hollingsworth.arsnouveau.api.util.PerkUtil;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = PerkUtil.class, remap = false)
public abstract class MixinEquippedPerks {
    @WrapMethod(method = "getPerksFromLiving", require = 0)
    private static List<PerkInstance> coo$perks(LivingEntity entity, Operation<List<PerkInstance>> original) {
        if (!CoOConfig.arsnouveauCollectPerksDirectly) return original.call(entity);
        List<PerkInstance> result = new ArrayList<>();
        for (var stack : entity.getArmorSlots()) {
            var holder = PerkUtil.getPerkHolder(stack);
            if (holder != null) result.addAll(holder.getPerkInstances());
        }
        return result;
    }
}
