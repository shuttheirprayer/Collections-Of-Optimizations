package com.misanthropy.collections_of_optimizations.mixin.somakespells;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.SomakeSpellsUuidCache;
import com.somakespells.equipment.EquipmentRuleEngine;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

import java.util.UUID;

@Mixin(value = EquipmentRuleEngine.class, remap = false)
public abstract class MixinSomakeModifierUuid {
    @WrapMethod(method = "modifierUuid", require = 0)
    private static UUID coo$modifierUuid(ResourceLocation id, Operation<UUID> original) {
        if (!CoOConfig.somakespellsCacheBalanceUuids || id == null
                || id.getNamespace().equals("minecraft") && id.getPath().startsWith("uuid/")) {
            return original.call(id);
        }
        return SomakeSpellsUuidCache.get(id.toString());
    }
}
