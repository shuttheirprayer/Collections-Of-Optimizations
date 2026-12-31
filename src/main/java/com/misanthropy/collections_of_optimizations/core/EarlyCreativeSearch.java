package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class EarlyCreativeSearch {

    public static final int SMALL_TAB = 1000;

    private static Collection<ItemStack> source;
    private static String[] names;
    private static volatile boolean answered;

    private EarlyCreativeSearch() {
    }

    public static List<ItemStack> search(Collection<ItemStack> stacks, String text, boolean tags) {
        answered = true;
        int colon = text.indexOf(':');
        String namespace = colon < 0 ? "" : text.substring(0, colon).trim();
        String path = colon < 0 ? text : text.substring(colon + 1).trim();
        List<ItemStack> found = new ArrayList<>();
        if (tags) {
            for (ItemStack stack : stacks) {
                if (stack.getTags().anyMatch(tag -> matches(tag.location(), namespace, path))) {
                    found.add(stack);
                }
            }
            return found;
        }
        String[] texts = namesOf(stacks);
        int i = 0;
        for (ItemStack stack : stacks) {
            if (texts[i++].contains(text) || colon >= 0 && matches(BuiltInRegistries.ITEM.getKey(stack.getItem()), namespace, path)) {
                found.add(stack);
            }
        }
        return found;
    }

    public static void indexReady() {
        Minecraft.getInstance().execute(() -> {
            source = null;
            names = null;
            if (answered) {
                answered = false;
                if (Minecraft.getInstance().screen instanceof CreativeSearchScreen screen) {
                    screen.coo$repeatSearch();
                }
            }
        });
    }

    private static boolean matches(ResourceLocation id, String namespace, String path) {
        return id.getNamespace().contains(namespace) && id.getPath().contains(path);
    }

    private static String[] namesOf(Collection<ItemStack> stacks) {
        if (source != stacks || names == null || names.length != stacks.size()) {
            String[] built = new String[stacks.size()];
            int i = 0;
            for (ItemStack stack : stacks) {
                built[i++] = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
            }
            names = built;
            source = stacks;
        }
        return names;
    }
}
