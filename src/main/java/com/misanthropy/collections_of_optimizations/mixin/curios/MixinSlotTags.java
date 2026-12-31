package com.misanthropy.collections_of_optimizations.mixin.curios;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.mixin.CuriosImplMixinHooks;

import java.util.concurrent.ConcurrentHashMap;

@Mixin(value = CuriosImplMixinHooks.class, remap = false)
public abstract class MixinSlotTags {
    @Unique private static final ConcurrentHashMap<String, TagKey<Item>> coo$keys = new ConcurrentHashMap<>();
    @Unique private static final TagKey<Item> coo$any = ItemTags.create(new ResourceLocation("curios", "curio"));

    @WrapMethod(method = "lambda$static$9(Ltop/theillusivec4/curios/api/SlotResult;)Z", require = 0)
    private static boolean coo$testSlot(SlotResult slot, Operation<Boolean> original) {
        if (!CoOConfig.curiosReuseSlotTags || slot == null || slot.slotContext() == null || slot.slotContext().identifier() == null) {
            return original.call(slot);
        }
        String id = slot.slotContext().identifier();
        TagKey<Item> key = coo$keys.get(id);
        if (key == null) {
            key = ItemTags.create(new ResourceLocation("curios", id));
            if (coo$keys.size() < 256) coo$keys.putIfAbsent(id, key);
        }
        return slot.stack().is(key) || slot.stack().is(coo$any);
    }
}
