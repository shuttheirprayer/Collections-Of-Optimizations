package com.misanthropy.collections_of_optimizations.mixin.somakespells;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.somakespells.equipment.EquipmentRule;
import com.somakespells.equipment.EquipmentRuleEngine;
import com.somakespells.equipment.EquipmentRuleSnapshot;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

import java.util.List;

@Mixin(value = EquipmentRuleEngine.class, remap = false)
public abstract class MixinSomakeRuleMiss {
    @WrapMethod(
            method = "apply(Lnet/minecraftforge/event/ItemAttributeModifierEvent;Lcom/somakespells/equipment/EquipmentRuleSnapshot;Ljava/util/List;Ljava/util/List;)I",
            require = 0
    )
    private static int coo$itemRules(ItemAttributeModifierEvent event, EquipmentRuleSnapshot snapshot,
                                     List<?> baseline, List<?> projected, Operation<Integer> original) {
        if (CoOConfig.somakespellsSkipRuleMiss && projected != null && projected.isEmpty()
                && coo$unmatched(event.getItemStack(), snapshot)) {
            return 0;
        }
        return original.call(event, snapshot, baseline, projected);
    }

    @WrapMethod(
            method = "apply(Ltop/theillusivec4/curios/api/event/CurioAttributeModifierEvent;Lcom/somakespells/equipment/EquipmentRuleSnapshot;Ljava/util/List;)I",
            require = 0
    )
    private static int coo$curioRules(CurioAttributeModifierEvent event, EquipmentRuleSnapshot snapshot,
                                      List<?> baseline, Operation<Integer> original) {
        if (CoOConfig.somakespellsSkipRuleMiss && coo$unmatched(event.getItemStack(), snapshot)) {
            return 0;
        }
        return original.call(event, snapshot, baseline);
    }

    @Unique
    private static boolean coo$unmatched(ItemStack stack, EquipmentRuleSnapshot snapshot) {
        if (UpgradeData.hasUpgradeData(stack)) return false;
        List<EquipmentRule> rules = snapshot.rules();
        if (rules.isEmpty()) return true;
        ResourceLocation item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (item == null) return false;
        for (int i = 0; i < rules.size(); i++) {
            EquipmentRule.Selector selector = rules.get(i).selector();
            if (!selector.namespace().isEmpty() && !selector.namespace().equals(item.getNamespace())) continue;
            if (!selector.prefix().isEmpty() && !item.getPath().startsWith(selector.prefix())) continue;
            if (!selector.items().isEmpty() && !selector.items().contains(item)) continue;
            return false;
        }
        return true;
    }
}
