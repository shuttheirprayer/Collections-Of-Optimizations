package com.misanthropy.collections_of_optimizations.mixin.embeddium;

import com.misanthropy.collections_of_optimizations.core.EntityRenderLookups;
import com.misanthropy.collections_of_optimizations.core.SectionVisibilityMemo;
import it.unimi.dsi.fastutil.HashCommon;
import me.jellysquid.mods.sodium.client.render.chunk.RenderSectionManager;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = RenderSectionManager.class, remap = false)
public abstract class MixinRenderSectionManagerVisibleMemo implements SectionVisibilityMemo {

    @Unique
    private static final int COO$MASK = 1023;

    @Unique
    private final long[] coo$keys = new long[COO$MASK + 1];

    @Unique
    private final long[] coo$verdicts = new long[COO$MASK + 1];

    @Shadow
    private int lastUpdatedFrame;

    @Shadow
    public abstract boolean isSectionVisible(int x, int y, int z);

    @Override
    public boolean coo$isSectionVisibleMemo(int x, int y, int z) {
        if (!EntityRenderLookups.enabled) {
            return this.isSectionVisible(x, y, z);
        }
        long key = SectionPos.asLong(x, y, z);
        int slot = (int) HashCommon.mix(key) & COO$MASK;
        long frame = (long) this.lastUpdatedFrame << 32;
        long verdict = this.coo$verdicts[slot];
        if (this.coo$keys[slot] == key && (verdict & 0xFFFFFFFF00000001L) == (frame | 1L)) {
            return (verdict & 2L) != 0L;
        }
        boolean visible = this.isSectionVisible(x, y, z);
        this.coo$keys[slot] = key;
        this.coo$verdicts[slot] = frame | (visible ? 3L : 1L);
        return visible;
    }
}
