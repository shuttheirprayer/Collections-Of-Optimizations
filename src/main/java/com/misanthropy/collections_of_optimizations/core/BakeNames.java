package com.misanthropy.collections_of_optimizations.core;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.embeddedt.modernfix.forge.dynresources.ModelLocationBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class BakeNames {
    private static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations");
    private static final boolean VERIFY = Boolean.getBoolean("coo.verifyModelNames");
    private static final ThreadLocal<List<InsertionOrderedLinkedSet<Object>>> OPEN = ThreadLocal.withInitial(ArrayList::new);

    private BakeNames() {
    }

    public static void opened(InsertionOrderedLinkedSet<Object> names) {
        if (CoOConfig.modernfixReleaseModelNames) {
            OPEN.get().add(names);
        }
    }

    public static void eventDone() {
        List<InsertionOrderedLinkedSet<Object>> open = OPEN.get();
        OPEN.remove();
        for (InsertionOrderedLinkedSet<Object> names : open) {
            letGo(names);
        }
    }

    private static void letGo(InsertionOrderedLinkedSet<Object> names) {
        ObjectArrayList<Object> order = names.inOrder();
        if (order == null) {
            return;
        }
        int blocks = 0;
        while (blocks < order.size() && !(order.get(blocks) instanceof ModelResourceLocation name && name.getVariant().equals("inventory"))) {
            blocks++;
        }
        if (blocks == order.size()) {
            return;
        }
        Object[] rest = order.subList(blocks, order.size()).toArray();
        int size = order.size();
        if (VERIFY) {
            InsertionOrderedLinkedSet<Object> built = build(size, rest);
            LOGGER.info("Model names built again: {}", order.equals(built.inOrder()) ? "all equal" : "DIFFERENT");
        }
        names.letGo(() -> {
            long start = System.nanoTime();
            InsertionOrderedLinkedSet<Object> built = build(size, rest);
            LOGGER.info("Built the {} model names again in {} ms, asked by {}", built.size(), (System.nanoTime() - start) / 1_000_000, asker());
            return built;
        });
        LOGGER.info("Let go of {} model names after the model event", blocks);
    }

    private static String asker() {
        return StackWalker.getInstance().walk(frames -> frames.map(StackWalker.StackFrame::getClassName)
                .filter(name -> !name.startsWith("com.misanthropy.collections_of_optimizations.core.") && !name.startsWith("java.") && !name.startsWith("com.google.") && !name.startsWith("it.unimi.") && !name.startsWith("org.embeddedt."))
                .limit(3).collect(Collectors.joining(" < ")));
    }

    private static InsertionOrderedLinkedSet<Object> build(int size, Object[] rest) {
        InsertionOrderedLinkedSet<ResourceLocation> names = new InsertionOrderedLinkedSet<>(size);
        ModelLocationBuilder builder = new ModelLocationBuilder();
        BuiltInRegistries.BLOCK.entrySet().forEach(entry -> builder.generateForBlock(names, entry.getValue(), entry.getKey().location()));
        for (Object name : rest) {
            names.add((ResourceLocation) name);
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        InsertionOrderedLinkedSet<Object> result = (InsertionOrderedLinkedSet) names;
        return result;
    }
}
