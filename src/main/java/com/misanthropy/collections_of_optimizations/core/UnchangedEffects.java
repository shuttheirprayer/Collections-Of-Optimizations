package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.lang.reflect.Method;
import java.util.Map;

public final class UnchangedEffects {

    private static final ClassValue<Boolean> PLAIN = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                for (Class<?> each = type; each != MobEffect.class; each = each.getSuperclass()) {
                    for (Method method : each.getDeclaredMethods()) {
                        Class<?>[] parameters = method.getParameterTypes();
                        if (parameters.length == 3 && parameters[0] == LivingEntity.class && parameters[1] == AttributeMap.class && parameters[2] == int.class) {
                            return false;
                        }
                    }
                }
                return true;
            } catch (Throwable unreadable) {
                return false;
            }
        }
    };

    private UnchangedEffects() {
    }

    public static boolean alreadyApplied(MobEffect effect, AttributeMap attributes, int amplifier) {
        if (!PLAIN.get(effect.getClass())) {
            return false;
        }
        Map<Attribute, AttributeModifier> modifiers = effect.getAttributeModifiers();
        if (modifiers.isEmpty()) {
            return true;
        }
        String name = effect.getDescriptionId() + " " + amplifier;
        for (Map.Entry<Attribute, AttributeModifier> entry : modifiers.entrySet()) {
            AttributeInstance instance = attributes.getInstance(entry.getKey());
            if (instance == null) {
                continue;
            }
            AttributeModifier wanted = entry.getValue();
            AttributeModifier present = instance.getModifier(wanted.getId());
            if (present == null || present.getOperation() != wanted.getOperation()
                    || present.getAmount() != effect.getAttributeModifierValue(amplifier, wanted) || !name.equals(present.getName())) {
                return false;
            }
        }
        return true;
    }
}
