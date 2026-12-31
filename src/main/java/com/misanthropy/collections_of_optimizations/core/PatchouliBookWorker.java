package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import vazkii.patchouli.client.book.BookContents;
import vazkii.patchouli.client.book.BookContentsBuilder;
import vazkii.patchouli.client.book.ClientBookRegistry;
import vazkii.patchouli.common.base.PatchouliConfig;
import vazkii.patchouli.common.book.Book;
import vazkii.patchouli.common.book.BookRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class PatchouliBookWorker {

    private static PatchouliBookWorker pending;
    private static Map<Book, BookContents> ready;

    private final Map<Book, BookContents> contents = new ConcurrentHashMap<>();
    private final CompletableFuture<Void> done = new CompletableFuture<>();
    private final Thread thread;
    private volatile boolean cancelled;

    private PatchouliBookWorker(Level level, List<Book> books) {
        thread = new Thread(() -> build(level, books), "CoO Guide Books");
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        thread.setContextClassLoader(PatchouliBookWorker.class.getClassLoader());
    }

    public static boolean begin() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !minecraft.isSameThread()) {
            return false;
        }
        cancel();
        ClientBookRegistry.INSTANCE.currentLang = minecraft.getLanguageManager().getSelected();
        PatchouliConfig.reloadBuiltinFlags();
        PatchouliBookWorker worker = new PatchouliBookWorker(minecraft.level, new ArrayList<>(BookRegistry.INSTANCE.books.values()));
        pending = worker;
        worker.done.thenRunAsync(() -> apply(worker), minecraft);
        worker.thread.start();
        return true;
    }

    public static boolean isPending() {
        return pending != null;
    }

    public static void cancel() {
        if (ready == null && pending != null) {
            pending.cancelled = true;
            pending = null;
        }
    }

    public static void finishNow() {
        PatchouliBookWorker worker = pending;
        if (worker != null && Minecraft.getInstance().isSameThread()) {
            worker.thread.setPriority(Thread.NORM_PRIORITY);
            worker.done.join();
            apply(worker);
        }
    }

    public static BookContents take(Book book) {
        return ready == null ? null : ready.remove(book);
    }

    private static void apply(PatchouliBookWorker worker) {
        if (pending != worker) {
            return;
        }
        ready = worker.contents;
        try {
            ClientBookRegistry.INSTANCE.reload();
        } finally {
            ready = null;
            pending = null;
        }
    }

    private void build(Level level, List<Book> books) {
        try {
            for (Book book : books) {
                if (cancelled) {
                    return;
                }
                try {
                    contents.put(book, BookContentsBuilder.loadAndBuildFor(level, book, false));
                } catch (Exception | LinkageError ignored) {
                }
            }
        } finally {
            done.complete(null);
        }
    }
}
