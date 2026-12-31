package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.Ticket;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.SortedArraySet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collections;
import java.util.Iterator;

@Mixin(DistanceManager.class)
public abstract class MixinPermanentTicketIterator {

    @WrapOperation(method = "purgeStaleTickets", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/SortedArraySet;iterator()Ljava/util/Iterator;"), require = 0)
    private Iterator<Ticket<?>> coo$expiringTickets(SortedArraySet<Ticket<?>> tickets, Operation<Iterator<Ticket<?>>> original) {
        if (CoOConfig.vanillaSkipPermanentTicketIterator && tickets.getClass() == SortedArraySet.class && tickets.size() == 1) {
            TicketType<?> type = tickets.first().getType();
            if (type.getClass() == TicketType.class && type.timeout() == 0) {
                return Collections.emptyIterator();
            }
        }
        return original.call(tickets);
    }
}
