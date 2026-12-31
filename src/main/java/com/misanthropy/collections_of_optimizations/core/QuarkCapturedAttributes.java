package com.misanthropy.collections_of_optimizations.core;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.item.ItemStack;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.HashMap;
import java.util.Map;

public final class QuarkCapturedAttributes {

    private static final VarHandle FIELD = find();

    private QuarkCapturedAttributes() {
    }

    private static VarHandle find() {
        try {
            VarHandle field = MethodHandles.privateLookupIn(ItemStack.class, MethodHandles.lookup()).findVarHandle(ItemStack.class, "capturedAttributes", Map.class);
            return field.isAccessModeSupported(VarHandle.AccessMode.SET) ? field : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    public static Map<?, ?> initialMap() {
        return FIELD != null && CoOConfig.quarkLazyCapturedAttributes ? null : new HashMap<>();
    }

    public static void ensure(ItemStack stack) {
        if (FIELD != null && FIELD.get(stack) == null) {
            FIELD.set(stack, new HashMap<>());
        }
    }
}
