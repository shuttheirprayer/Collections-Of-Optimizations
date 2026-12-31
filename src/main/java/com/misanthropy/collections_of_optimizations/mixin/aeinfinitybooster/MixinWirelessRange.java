package com.misanthropy.collections_of_optimizations.mixin.aeinfinitybooster;

import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.implementations.menuobjects.ItemMenuHost;
import appeng.api.networking.IGrid;
import appeng.blockentity.networking.WirelessAccessPointBlockEntity;
import appeng.helpers.WirelessTerminalMenuHost;
import appeng.me.Grid;
import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.WirelessRangeScan;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WirelessTerminalMenuHost.class, priority = 1500, remap = false)
public abstract class MixinWirelessRange {
    @Unique
    private static final ThreadLocal<WirelessRangeScan> coo$rangeScan = ThreadLocal.withInitial(WirelessRangeScan::new);

    @WrapMethod(method = "rangeCheck()Z", require = 0)
    private boolean coo$checkNetwork(Operation<Boolean> original) {
        if (!CoOConfig.aeinfinityboosterReuseCardScan) {
            return original.call();
        }
        WirelessRangeScan scan = coo$rangeScan.get();
        scan.enter(this);
        try {
            return original.call();
        } finally {
            scan.leave();
        }
    }

    @TargetHandler(mixin = "uk.co.hexeption.aeinfinitybooster.mixins.MixinWirelessTerminalMenuHost", name = "testWap")
    @WrapMethod(method = "@MixinSquared:Handler", require = 0)
    private void coo$scanCards(IWirelessAccessPoint point, CallbackInfoReturnable<Double> cir, Operation<Void> original) {
        WirelessRangeScan scan = coo$rangeScan.get();
        if (!scan.active(this) || cir.isCancelled() || point == null || point.getClass() != WirelessAccessPointBlockEntity.class) {
            original.call(point, cir);
            return;
        }
        IGrid grid = point.getGrid();
        Level level = ((BlockEntity) point).getLevel();
        if (grid == null || grid.getClass() != Grid.class || level == null) {
            original.call(point, cir);
            return;
        }
        Level playerLevel = ((ItemMenuHost) (Object) this).getPlayer().level();
        boolean sameDimension = playerLevel.dimension().location().equals(level.dimension().location());
        if (!scan.known(grid, sameDimension)) {
            original.call(point, cir);
            scan.record(sameDimension, cir.isCancelled() ? cir.getReturnValue() : null);
            return;
        }
        Double override = scan.result(sameDimension);
        if (override != null) {
            cir.setReturnValue(override);
        }
    }
}
