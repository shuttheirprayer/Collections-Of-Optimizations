package com.misanthropy.collections_of_optimizations.mixin.ae2insertexportcard;

import appeng.api.implementations.menuobjects.ItemMenuHost;
import appeng.api.networking.IGrid;
import appeng.helpers.WirelessTerminalMenuHost;
import appeng.items.tools.powered.WirelessCraftingTerminalItem;
import appeng.items.tools.powered.WirelessTerminalItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = WirelessTerminalItem.class, priority = 1500, remap = false)
public abstract class MixinIdleTerminal {
    @WrapOperation(
            method = {"m_6883_", "inventoryTick"},
            at = @At(value = "INVOKE", target = "Lappeng/items/tools/powered/WirelessTerminalItem;getMenuHost(Lnet/minecraft/world/entity/player/Player;ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/BlockPos;)Lappeng/api/implementations/menuobjects/ItemMenuHost;"),
            require = 0, remap = false
    )
    private ItemMenuHost coo$skipEmptyHost(WirelessTerminalItem terminal, Player player, int slot, ItemStack stack,
                                            BlockPos pos, Operation<ItemMenuHost> original, @Local(ordinal = 0) IGrid grid) {
        if (CoOConfig.ae2insertexportcardSkipIdleTerminal && grid != null && coo$stockTerminal(terminal)) {
            CompoundTag tag = stack.getTag();
            if (tag != null && coo$empty(tag.get("upgrades")) && coo$empty(tag.get("craftingGrid"))) {
                return null;
            }
        }
        return original.call(terminal, player, slot, stack, pos);
    }

    @WrapOperation(
            method = {"m_6883_", "inventoryTick"},
            at = @At(value = "INVOKE", target = "Lappeng/helpers/WirelessTerminalMenuHost;rangeCheck()Z"),
            require = 0, remap = false
    )
    private boolean coo$skipIdleScan(WirelessTerminalMenuHost host, Operation<Boolean> original,
                                     @Local(argsOnly = true) ItemStack stack) {
        if (CoOConfig.ae2insertexportcardSkipIdleTerminal && coo$stockTerminal(stack.getItem())) {
            CompoundTag tag = stack.getTag();
            if (tag != null && !coo$mayTransfer(tag.get("upgrades"))) {
                return false;
            }
        }
        return original.call(host);
    }

    @Unique
    private static boolean coo$stockTerminal(Object item) {
        return item.getClass() == WirelessTerminalItem.class || item.getClass() == WirelessCraftingTerminalItem.class;
    }

    @Unique
    private static boolean coo$empty(Tag value) {
        return value == null || value instanceof ListTag list && list.isEmpty();
    }

    @Unique
    private static boolean coo$mayTransfer(Tag value) {
        if (coo$empty(value)) {
            return false;
        }
        if (!(value instanceof ListTag list) || list.getElementType() != Tag.TAG_COMPOUND) {
            return true;
        }
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            String id = entry.getString("id");
            if ("ae2insertexportcard:insert_card".equals(id) || "ae2insertexportcard:export_card".equals(id)
                    || entry.contains("tag") && !entry.contains("tag", Tag.TAG_COMPOUND)) {
                return true;
            }
        }
        return false;
    }
}
