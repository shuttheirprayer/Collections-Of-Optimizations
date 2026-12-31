package com.misanthropy.collections_of_optimizations.mixin.lootr;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import noobanidus.mods.lootr.block.entities.TileTicker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

@Mixin(value = TileTicker.class, remap = false)
public abstract class MixinTileTicker {

    @Shadow
    @Final
    private static Set<TileTicker.Entry> tileEntries;

    @Shadow
    @Final
    private static Set<TileTicker.Entry> pendingEntries;

    @Shadow
    @Final
    private static Object listLock;

    @Unique
    private static int coo$passStart;

    static {
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            synchronized (listLock) {
                tileEntries.clear();
                pendingEntries.clear();
                coo$passStart = 0;
            }
        });
    }

    @Inject(
            method = "serverTick(Lnet/minecraftforge/event/TickEvent$ServerTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void coo$skipIdlePass(TickEvent.ServerTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (CoOConfig.lootrTileTickerInterval > 1 && ServerLifecycleHooks.getCurrentServer().getTickCount() % CoOConfig.lootrTileTickerInterval != 0) {
            ci.cancel();
            return;
        }
        if (!CoOConfig.lootrSkipIdleTileTicker) {
            return;
        }
        if (tileEntries.isEmpty() && pendingEntries.isEmpty()) {
            ci.cancel();
        }
    }

    @WrapOperation(
            method = "serverTick(Lnet/minecraftforge/event/TickEvent$ServerTickEvent;)V",
            at = @At(
                    value = "NEW",
                    target = "(Ljava/util/Collection;)Lit/unimi/dsi/fastutil/objects/ObjectOpenHashSet;",
                    ordinal = 1
            ),
            require = 0
    )
    private static ObjectOpenHashSet coo$boundWorkingCopy(Collection source, Operation<ObjectOpenHashSet> original) {
        int budget = CoOConfig.lootrTileTickerBudget;
        if (budget <= 0 || source.size() <= budget) {
            return original.call(source);
        }

        int start = coo$passStart < source.size() ? coo$passStart : 0;
        ObjectOpenHashSet<Object> bounded = new ObjectOpenHashSet<>(budget);
        Iterator<?> iterator = source.iterator();
        for (int i = 0; i < start; i++) {
            iterator.next();
        }
        while (bounded.size() < budget && iterator.hasNext()) {
            bounded.add(iterator.next());
        }
        coo$passStart = iterator.hasNext() ? start + bounded.size() : 0;
        return bounded;
    }
}
