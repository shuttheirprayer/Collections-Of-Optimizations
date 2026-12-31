package com.misanthropy.collections_of_optimizations.core;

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
import net.minecraft.nbt.Tag;

public final class ScryingTagBounds {
    private ScryingTagBounds() {}

    public static boolean fits(Tag tag) {
        return remaining(tag, 15000, 0) >= 0;
    }

    private static int remaining(Tag tag, int budget, int depth) {
        if (budget < 1 || depth > 24 || tag == null) {
            return -1;
        }
        Class<?> type = tag.getClass();
        if (type == CompoundTag.class) {
            CompoundTag compound = (CompoundTag) tag;
            budget -= 2;
            for (String key : compound.getAllKeys()) {
                if (key.length() > budget) return -1;
                budget = remaining(compound.get(key), budget - key.length() * 2 - 4, depth + 1);
                if (budget < 0) return -1;
            }
            return budget;
        }
        if (type == ListTag.class) {
            ListTag list = (ListTag) tag;
            budget -= 2;
            for (int i = 0; i < list.size(); i++) {
                budget = remaining(list.get(i), budget - 1, depth + 1);
                if (budget < 0) return -1;
            }
            return budget;
        }
        if (type == StringTag.class) {
            int length = tag.getAsString().length();
            return length > budget ? -1 : budget - length * 2 - 2;
        }
        if (type == ByteArrayTag.class) return array(budget, ((ByteArrayTag) tag).size(), 6);
        if (type == IntArrayTag.class) return array(budget, ((IntArrayTag) tag).size(), 12);
        if (type == LongArrayTag.class) return array(budget, ((LongArrayTag) tag).size(), 22);
        if (type == ByteTag.class || type == ShortTag.class || type == IntTag.class || type == LongTag.class
                || type == FloatTag.class || type == DoubleTag.class || type == EndTag.class) {
            return budget - 32;
        }
        return -1;
    }

    private static int array(int budget, int size, int width) {
        return size > budget ? -1 : budget - 4 - size * width;
    }
}
