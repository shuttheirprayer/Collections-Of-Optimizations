package com.misanthropy.collections_of_optimizations.mixin.somakespells;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.AttributeBaseline;
import com.somakespells.equipment.EquipmentModifier;
import com.somakespells.equipment.EquipmentSlotGroup;
import com.somakespells.event.AttributeBalanceHandler;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(value = AttributeBalanceHandler.class, remap = false)
public abstract class MixinSomakeBaselineCapture {
    @Unique private static volatile boolean coo$itemReader;
    @Unique private static volatile boolean coo$curioReader;

    @Inject(
            method = "captureItemBaseline",
            at = @At(value = "FIELD", target = "Lcom/somakespells/event/AttributeBalanceHandler;BASELINES:Ljava/util/Map;"),
            cancellable = true, require = 0
    )
    private static void coo$captureItem(ItemAttributeModifierEvent event, CallbackInfo ci) {
        if (coo$itemReader && CoOConfig.somakespellsEventBaselines && event instanceof AttributeBaseline holder) {
            Multimap<Attribute, AttributeModifier> values = event.getModifiers();
            holder.coo$exchangeBaseline(values.isEmpty() ? List.of() : coo$snapshot(values, EquipmentSlotGroup.bySlot(event.getSlotType())));
            ci.cancel();
        }
    }

    @Inject(method = "captureCurioBaseline", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$captureCurio(CurioAttributeModifierEvent event, CallbackInfo ci) {
        if (coo$curioReader && CoOConfig.somakespellsEventBaselines && event instanceof AttributeBaseline holder) {
            Multimap<Attribute, AttributeModifier> values = event.getModifiers();
            holder.coo$exchangeBaseline(values.isEmpty() ? List.of() : coo$snapshot(values, EquipmentSlotGroup.ANY));
            ci.cancel();
        }
    }

    @Unique
    private static List<EquipmentModifier> coo$snapshot(Multimap<Attribute, AttributeModifier> values, EquipmentSlotGroup slot) {
        List<EquipmentModifier> result = new ArrayList<>(values.size());
        for (Map.Entry<Attribute, AttributeModifier> entry : values.entries()) {
            result.add(new EquipmentModifier(entry.getKey(), entry.getValue(), slot));
        }
        return result;
    }

    @WrapOperation(
            method = {"modifyItemAttributes", "modifyCurioAttributes"},
            at = @At(value = "INVOKE", target = "Ljava/util/Map;remove(Ljava/lang/Object;)Ljava/lang/Object;"),
            remap = false, require = 0
    )
    private static Object coo$takeBaseline(Map<?, ?> map, Object event, Operation<Object> original) {
        if (event instanceof AttributeBaseline holder) {
            if (event instanceof ItemAttributeModifierEvent && !coo$itemReader) coo$itemReader = true;
            if (event instanceof CurioAttributeModifierEvent && !coo$curioReader) coo$curioReader = true;
            List<?> captured = holder.coo$exchangeBaseline(null);
            if (captured != null) return captured;
        }
        return original.call(map, event);
    }
}
