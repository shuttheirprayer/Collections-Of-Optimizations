package com.misanthropy.collections_of_optimizations.core;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.event.CurioEquipEvent;
import top.theillusivec4.curios.api.event.CurioUnequipEvent;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.Collections;
import java.util.Set;

public final class CurioPresenceCache {

    private static final Set<Item> NO_INVENTORY = Collections.unmodifiableSet(new ReferenceOpenHashSet<>(0));

    private static volatile long slotsEpoch;

    private CurioPresenceCache() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(CurioPresenceCache::onCurioChanged);
        MinecraftForge.EVENT_BUS.addListener(CurioPresenceCache::onCurioEquip);
        MinecraftForge.EVENT_BUS.addListener(CurioPresenceCache::onCurioUnequip);
        MinecraftForge.EVENT_BUS.addListener(CurioPresenceCache::onDatapackSync);
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            slotsEpoch++;
        }
    }

    private static void onCurioChanged(CurioChangeEvent event) {
        invalidate(event.getEntity());
    }

    private static void onCurioEquip(CurioEquipEvent event) {
        invalidate(event.getEntity());
    }

    private static void onCurioUnequip(CurioUnequipEvent event) {
        invalidate(event.getEntity());
    }

    public static void invalidate(LivingEntity entity) {
        if (entity instanceof CurioPresenceHolder holder) {
            holder.coo$invalidateCurioPresence();
        }
    }

    public static boolean mayHaveEquipped(LivingEntity entity, Item item) {
        if (item == null) {
            return true;
        }
        Set<Item> equipped = equippedItems(entity);
        return equipped == null || equipped.contains(item);
    }

    public static Boolean equippedInstanceOf(LivingEntity entity, Class<?> type) {
        if (type == null) {
            return null;
        }
        Set<Item> equipped = equippedItems(entity);
        if (equipped == null) {
            return null;
        }
        if (equipped instanceof EquippedItemSet<Item> snapshot) {
            return snapshot.anyInstanceOf(type);
        }
        for (Item item : equipped) {
            if (type.isInstance(item)) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    public static Set<Item> equippedItems(LivingEntity entity) {
        if (!(entity instanceof CurioPresenceHolder holder)) {
            return null;
        }

        long stamp = entity.tickCount;
        long noInventoryStamp = -1L - slotsEpoch;
        Set<Item> cached = holder.coo$curioPresence();
        if (cached != null) {
            long cachedStamp = holder.coo$curioPresenceStamp();
            if (cachedStamp == stamp || cachedStamp == noInventoryStamp) {
                return cached;
            }
        }

        Set<Item> built = build(entity, cached);
        if (built != null) {
            boolean lasting = (built == NO_INVENTORY || CoOConfig.curiosLastingMobPresence) && !(entity instanceof Player) && !entity.level().isClientSide;
            holder.coo$storeCurioPresence(built, lasting ? noInventoryStamp : stamp);
        }
        return built;
    }

    private static Set<Item> build(LivingEntity entity, Set<Item> cached) {
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(entity).orElse(null);
        if (handler == null) {
            return NO_INVENTORY;
        }

        boolean reuse = CoOConfig.curiosReuseEquippedSet && entity instanceof Player;
        EquippedItemSet<Item> previous = reuse && cached instanceof EquippedItemSet<Item> snapshot ? snapshot : null;
        EquippedItemSet<Item> building = null;
        int count = 0;
        Set<Item> items = null;
        try {
            for (ICurioStacksHandler stacksHandler : handler.getCurios().values()) {
                IDynamicStackHandler stackHandler = stacksHandler.getStacks();
                for (int i = 0, slots = stackHandler.getSlots(); i < slots; i++) {
                    ItemStack stack = stackHandler.getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        if (reuse) {
                            building = EquippedItemSet.accept(previous, building, count++, stack.getItem());
                            continue;
                        }
                        if (items == null) {
                            items = new ReferenceOpenHashSet<>(8);
                        }
                        items.add(stack.getItem());
                    }
                }
            }
        } catch (RuntimeException exception) {
            return null;
        }
        if (reuse) return EquippedItemSet.finish(previous, building, count);
        return items == null ? Collections.emptySet() : items;
    }
}
