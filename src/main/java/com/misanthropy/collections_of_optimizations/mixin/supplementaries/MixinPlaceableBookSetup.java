package com.misanthropy.collections_of_optimizations.mixin.supplementaries;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.BookType;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.PlaceableBookManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;

@Mixin(value = PlaceableBookManager.class, remap = false)
public abstract class MixinPlaceableBookSetup {

    @Unique
    private static boolean coo$booksReady;

    @WrapMethod(method = "setup", require = 0)
    private static void coo$setupBooksOnce(Operation<Void> original) {
        synchronized (PlaceableBookManager.class) {
            if (coo$booksReady) {
                return;
            }
            original.call();
            coo$booksReady = true;
        }
    }

    @WrapMethod(method = "getAll", require = 0)
    private static ArrayList<BookType> coo$getBooksAfterSetup(Operation<ArrayList<BookType>> original) {
        synchronized (PlaceableBookManager.class) {
            if (!coo$booksReady) {
                PlaceableBookManager.setup();
            }
            return original.call();
        }
    }
}
