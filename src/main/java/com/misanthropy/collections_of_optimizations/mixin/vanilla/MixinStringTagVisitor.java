package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.StringTagVisitor;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Arrays;
import java.util.Set;

@Mixin(StringTagVisitor.class)
public abstract class MixinStringTagVisitor {
    @Shadow @Final private StringBuilder builder;

    @Shadow
    protected static String handleEscape(String key) {
        throw new AssertionError();
    }

    @WrapMethod(method = "visitCompound", require = 0)
    private void coo$writeCompound(CompoundTag tag, Operation<Void> original) {
        if (!CoOConfig.vanillaSingleSnbtWriter || builder.length() != 0
                || ((Object) this).getClass() != StringTagVisitor.class || tag.getClass() != CompoundTag.class) {
            original.call(tag);
            return;
        }
        coo$append(tag);
    }

    @WrapMethod(method = "visitList", require = 0)
    private void coo$writeList(ListTag tag, Operation<Void> original) {
        if (!CoOConfig.vanillaSingleSnbtWriter || builder.length() != 0
                || ((Object) this).getClass() != StringTagVisitor.class || tag.getClass() != ListTag.class) {
            original.call(tag);
            return;
        }
        coo$append(tag);
    }

    @Unique
    private void coo$append(Tag tag) {
        Class<?> type = tag.getClass();
        if (type == CompoundTag.class) {
            CompoundTag compound = (CompoundTag) tag;
            builder.append('{');
            Set<String> keys = compound.getAllKeys();
            if (!keys.isEmpty()) {
                String[] sorted = keys.toArray(new String[keys.size()]);
                Arrays.sort(sorted);
                for (int i = 0; i < sorted.length; i++) {
                    if (i != 0) builder.append(',');
                    String key = sorted[i];
                    builder.append(handleEscape(key)).append(':');
                    coo$append(compound.get(key));
                }
            }
            builder.append('}');
        } else if (type == ListTag.class) {
            ListTag list = (ListTag) tag;
            builder.append('[');
            for (int i = 0; i < list.size(); i++) {
                if (i != 0) builder.append(',');
                coo$append(list.get(i));
            }
            builder.append(']');
        } else if (type == ByteTag.class || type == ShortTag.class || type == IntTag.class || type == LongTag.class
                || type == FloatTag.class || type == DoubleTag.class || type == StringTag.class || type == EndTag.class
                || type == ByteArrayTag.class || type == IntArrayTag.class || type == LongArrayTag.class) {
            tag.accept((StringTagVisitor) (Object) this);
        } else {
            builder.append(new StringTagVisitor().visit(tag));
        }
    }
}
