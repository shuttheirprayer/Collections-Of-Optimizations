package com.misanthropy.collections_of_optimizations.mixin.patchouli;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.core.PatchouliBookWorker;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.patchouli.client.book.BookContents;
import vazkii.patchouli.common.book.Book;

@Mixin(value = Book.class, remap = false)
public abstract class MixinBookPreparedContents {

    @WrapOperation(method = "reloadContents", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/BookContentsBuilder;loadAndBuildFor(Lnet/minecraft/world/level/Level;Lvazkii/patchouli/common/book/Book;Z)Lvazkii/patchouli/client/book/BookContents;"), require = 0)
    private BookContents coo$useBuiltContents(Level level, Book book, boolean singleBook, Operation<BookContents> original) {
        BookContents built = singleBook ? null : PatchouliBookWorker.take(book);
        return built == null ? original.call(level, book, singleBook) : built;
    }
}
