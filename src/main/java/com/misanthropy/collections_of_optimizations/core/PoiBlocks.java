package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerAboutToStartEvent;

public final class PoiBlocks {

    private static volatile int run = 1;

    private PoiBlocks() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> run++);
    }

    public static boolean isNever(BlockState state) {
        Block block = state.getBlock();
        Holder holder = (Holder) block;
        int now = run;
        int answer = holder.coo$poiAnswer();
        if (answer == now) {
            return true;
        }
        if (answer == -now) {
            return false;
        }
        boolean never = true;
        for (BlockState each : block.getStateDefinition().getPossibleStates()) {
            if (PoiTypes.forState(each).isPresent()) {
                never = false;
                break;
            }
        }
        holder.coo$setPoiAnswer(never ? now : -now);
        return never;
    }

    public interface Holder {

        int coo$poiAnswer();

        void coo$setPoiAnswer(int answer);
    }
}
