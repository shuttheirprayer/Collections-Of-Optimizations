package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EquipmentSlot.class)
public abstract class MixinDirectEquipmentSlot {
    @Inject(method = "byName", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$slotName(String name, CallbackInfoReturnable<EquipmentSlot> cir) {
        if (!CoOConfig.vanillaDirectEquipmentSlot || name == null) return;
        EquipmentSlot slot = switch (name) {
            case "mainhand" -> EquipmentSlot.MAINHAND;
            case "offhand" -> EquipmentSlot.OFFHAND;
            case "feet" -> EquipmentSlot.FEET;
            case "legs" -> EquipmentSlot.LEGS;
            case "chest" -> EquipmentSlot.CHEST;
            case "head" -> EquipmentSlot.HEAD;
            default -> null;
        };
        if (slot != null) cir.setReturnValue(slot);
    }

    @Inject(method = "byTypeAndIndex", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$slotIndex(EquipmentSlot.Type type, int index, CallbackInfoReturnable<EquipmentSlot> cir) {
        if (!CoOConfig.vanillaDirectEquipmentSlot) return;
        if (type == EquipmentSlot.Type.HAND) {
            if (index == 0) cir.setReturnValue(EquipmentSlot.MAINHAND);
            if (index == 1) cir.setReturnValue(EquipmentSlot.OFFHAND);
        } else if (type == EquipmentSlot.Type.ARMOR) {
            switch (index) {
                case 0 -> cir.setReturnValue(EquipmentSlot.FEET);
                case 1 -> cir.setReturnValue(EquipmentSlot.LEGS);
                case 2 -> cir.setReturnValue(EquipmentSlot.CHEST);
                case 3 -> cir.setReturnValue(EquipmentSlot.HEAD);
            }
        }
    }
}
