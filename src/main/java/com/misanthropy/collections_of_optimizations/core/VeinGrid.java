package com.misanthropy.collections_of_optimizations.core;

import blusunrize.immersiveengineering.api.excavator.MineralVein;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class VeinGrid {

    private static final int CELL_BITS = 6;
    private static final int REACH = 1 << CELL_BITS;
    private static final Map<Object, VeinGrid> GRIDS = new HashMap<>();

    private final Long2ObjectOpenHashMap<IntArrayList> cells = new Long2ObjectOpenHashMap<>();
    private final IntArrayList wide = new IntArrayList();
    private MineralVein first;
    private MineralVein last;
    private int known;

    private VeinGrid() {
    }

    public static Collection<MineralVein> near(Object dimension, Collection<MineralVein> all, ColumnPos pos) {
        if (!(all instanceof List<MineralVein> veins) || veins.size() < 16) {
            return all;
        }
        return GRIDS.computeIfAbsent(dimension, key -> new VeinGrid()).find(veins, pos);
    }

    private Collection<MineralVein> find(List<MineralVein> veins, ColumnPos pos) {
        int size = veins.size();
        if (known > size || known > 0 && (veins.get(0) != first || veins.get(known - 1) != last)) {
            cells.clear();
            wide.clear();
            known = 0;
        }
        if (known < size) {
            for (int i = known; i < size; i++) {
                MineralVein vein = veins.get(i);
                IntArrayList into = vein.getRadius() > REACH || vein.getRadius() < -REACH ? wide
                        : cells.computeIfAbsent(cell(vein.getPos().x() >> CELL_BITS, vein.getPos().z() >> CELL_BITS), key -> new IntArrayList(4));
                into.add(i);
            }
            first = veins.get(0);
            last = veins.get(size - 1);
            known = size;
        }
        IntArrayList found = new IntArrayList(wide);
        int cellX = pos.x() >> CELL_BITS;
        int cellZ = pos.z() >> CELL_BITS;
        for (int x = cellX - 1; x <= cellX + 1; x++) {
            for (int z = cellZ - 1; z <= cellZ + 1; z++) {
                IntArrayList cell = cells.get(cell(x, z));
                if (cell != null) {
                    found.addAll(cell);
                }
            }
        }
        found.sort(null);
        List<MineralVein> near = new ArrayList<>(found.size());
        for (int i = 0; i < found.size(); i++) {
            near.add(veins.get(found.getInt(i)));
        }
        return near;
    }

    private static long cell(int x, int z) {
        return ChunkPos.asLong(x, z);
    }
}
