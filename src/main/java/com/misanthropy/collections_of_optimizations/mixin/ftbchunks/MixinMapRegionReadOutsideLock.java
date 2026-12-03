package com.misanthropy.collections_of_optimizations.mixin.ftbchunks;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import dev.ftb.mods.ftbchunks.client.map.MapDimension;
import dev.ftb.mods.ftbchunks.client.map.MapRegion;
import dev.ftb.mods.ftbchunks.client.map.MapRegionData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.io.IOException;

@Mixin(value = MapRegion.class, remap = false)
public abstract class MixinMapRegionReadOutsideLock {

    @Shadow
    @Final
    public MapDimension dimension;

    @Shadow
    private MapRegionData data;

    @WrapMethod(method = "getDataBlocking", require = 0)
    private MapRegionData coo$readOutsideLock(Operation<MapRegionData> original) {
        if (!CoOConfig.ftbchunksReadOutsideLock || this.data != null) {
            return original.call();
        }
        MapRegionData fresh = new MapRegionData((MapRegion) (Object) this);
        try {
            fresh.read();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        synchronized (this.dimension.getManager().lock) {
            if (this.data == null) {
                this.data = fresh;
            }
        }
        return original.call();
    }
}
