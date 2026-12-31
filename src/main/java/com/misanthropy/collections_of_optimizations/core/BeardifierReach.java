package com.misanthropy.collections_of_optimizations.core;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

public final class BeardifierReach {

    public static final BeardifierReach NONE = new BeardifierReach(new Object[0], new Object[0]);

    private static final int MIN_TERMS = 8;
    private static final int COORD_LIMIT = 1 << 29;
    private static final int BURY_REACH = 5;
    private static final int BEARD_REACH = 11;
    private static final int KERNEL_LOW = -12;
    private static final int KERNEL_HIGH = 11;
    private static final int AXIS_SIZE = 16;

    private final Object[] pieces;
    private final Object[] junctions;
    private final int[] pieceMinX;
    private final int[] pieceMaxX;
    private final int[] pieceMinY;
    private final int[] pieceMaxY;
    private final int[] pieceMinZ;
    private final int[] pieceMaxZ;
    private final int[] junctionX;
    private final int[] junctionY;
    private final int[] junctionZ;

    private final long[] coordinates = new long[3 * AXIS_SIZE];
    private final long[] masks;
    private final int pieceWords;
    private final int stride;

    private final View pieceView = new View();
    private final View junctionView = new View();

    private boolean selected;
    private int lastX;
    private int lastY;
    private int lastZ;

    private BeardifierReach(Object[] pieces, Object[] junctions) {
        this.pieces = pieces;
        this.junctions = junctions;
        this.pieceMinX = new int[pieces.length];
        this.pieceMaxX = new int[pieces.length];
        this.pieceMinY = new int[pieces.length];
        this.pieceMaxY = new int[pieces.length];
        this.pieceMinZ = new int[pieces.length];
        this.pieceMaxZ = new int[pieces.length];
        this.junctionX = new int[junctions.length];
        this.junctionY = new int[junctions.length];
        this.junctionZ = new int[junctions.length];
        this.pieceWords = (pieces.length + 63) >>> 6;
        this.stride = this.pieceWords + ((junctions.length + 63) >>> 6);
        this.masks = new long[this.coordinates.length * this.stride];
        Arrays.fill(this.coordinates, Long.MIN_VALUE);
    }

    public static BeardifierReach plan(Object beardifier, ObjectListIterator<?> pieceIterator, ObjectListIterator<?> junctionIterator) {
        if (beardifier.getClass() != Beardifier.class || pieceIterator == null || junctionIterator == null
                || pieceIterator.hasPrevious() || junctionIterator.hasPrevious()) {
            return NONE;
        }
        List<Object> pieces = new ArrayList<>();
        List<Object> junctions = new ArrayList<>();
        try {
            while (pieceIterator.hasNext()) {
                pieces.add(pieceIterator.next());
            }
            while (junctionIterator.hasNext()) {
                junctions.add(junctionIterator.next());
            }
        } finally {
            pieceIterator.back(Integer.MAX_VALUE);
            junctionIterator.back(Integer.MAX_VALUE);
        }
        if (pieces.size() + junctions.size() < MIN_TERMS) {
            return NONE;
        }
        BeardifierReach reach = new BeardifierReach(pieces.toArray(), junctions.toArray());
        for (int i = 0; i < reach.pieces.length; i++) {
            if (!(reach.pieces[i] instanceof Beardifier.Rigid rigid) || rigid.getClass() != Beardifier.Rigid.class) {
                return NONE;
            }
            BoundingBox box = rigid.box();
            TerrainAdjustment adjustment = rigid.terrainAdjustment();
            if (box == null || box.getClass() != BoundingBox.class || adjustment == null
                    || box.minX() < -COORD_LIMIT || box.maxX() > COORD_LIMIT
                    || box.minY() < -COORD_LIMIT || box.maxY() > COORD_LIMIT
                    || box.minZ() < -COORD_LIMIT || box.maxZ() > COORD_LIMIT
                    || rigid.groundLevelDelta() < -COORD_LIMIT || rigid.groundLevelDelta() > COORD_LIMIT) {
                return NONE;
            }
            int ground = box.minY() + rigid.groundLevelDelta();
            int xz;
            switch (adjustment) {
                case NONE -> {
                    reach.pieceMinY[i] = 1;
                    reach.pieceMaxY[i] = 0;
                    continue;
                }
                case BURY -> {
                    xz = BURY_REACH;
                    reach.pieceMinY[i] = ground - BEARD_REACH;
                    reach.pieceMaxY[i] = ground + BEARD_REACH;
                }
                case BEARD_THIN -> {
                    xz = BEARD_REACH;
                    reach.pieceMinY[i] = ground + KERNEL_LOW;
                    reach.pieceMaxY[i] = ground + KERNEL_HIGH;
                }
                case BEARD_BOX -> {
                    xz = BEARD_REACH;
                    reach.pieceMinY[i] = ground - BEARD_REACH;
                    reach.pieceMaxY[i] = box.maxY() + BEARD_REACH;
                }
                default -> {
                    return NONE;
                }
            }
            reach.pieceMinX[i] = box.minX() - xz;
            reach.pieceMaxX[i] = box.maxX() + xz;
            reach.pieceMinZ[i] = box.minZ() - xz;
            reach.pieceMaxZ[i] = box.maxZ() + xz;
        }
        for (int i = 0; i < reach.junctions.length; i++) {
            if (!(reach.junctions[i] instanceof JigsawJunction junction) || junction.getClass() != JigsawJunction.class) {
                return NONE;
            }
            reach.junctionX[i] = junction.getSourceX();
            reach.junctionY[i] = junction.getSourceGroundY();
            reach.junctionZ[i] = junction.getSourceZ();
        }
        return reach;
    }

    @SuppressWarnings("unchecked")
    public <T> ObjectListIterator<T> pieces(int x, int y, int z) {
        this.select(x, y, z);
        return (ObjectListIterator<T>) this.pieceView;
    }

    @SuppressWarnings("unchecked")
    public <T> ObjectListIterator<T> junctions(int x, int y, int z) {
        this.select(x, y, z);
        return (ObjectListIterator<T>) this.junctionView;
    }

    private void select(int x, int y, int z) {
        if (this.selected && x == this.lastX && y == this.lastY && z == this.lastZ) {
            return;
        }
        int mx = this.axis(0, x, this.pieceMinX, this.pieceMaxX, this.junctionX);
        int my = this.axis(AXIS_SIZE, y, this.pieceMinY, this.pieceMaxY, this.junctionY);
        int mz = this.axis(2 * AXIS_SIZE, z, this.pieceMinZ, this.pieceMaxZ, this.junctionZ);
        this.pieceView.reset(this.pieces);
        this.junctionView.reset(this.junctions);
        this.collect(this.pieceView, mx, my, mz, 0, this.pieceWords);
        this.collect(this.junctionView, mx, my, mz, this.pieceWords, this.stride);
        this.lastX = x;
        this.lastY = y;
        this.lastZ = z;
        this.selected = true;
    }

    private int axis(int base, int coordinate, int[] min, int[] max, int[] junctions) {
        int slot = base + (coordinate & (AXIS_SIZE - 1));
        int start = slot * this.stride;
        if (this.coordinates[slot] == coordinate) {
            return start;
        }
        long[] masks = this.masks;
        Arrays.fill(masks, start, start + this.stride, 0L);
        for (int i = 0; i < min.length; i++) {
            if (coordinate >= min[i] && coordinate <= max[i]) {
                masks[start + (i >>> 6)] |= 1L << i;
            }
        }
        for (int i = 0; i < junctions.length; i++) {
            int delta = coordinate - junctions[i];
            if (delta >= KERNEL_LOW && delta <= KERNEL_HIGH) {
                masks[start + this.pieceWords + (i >>> 6)] |= 1L << i;
            }
        }
        this.coordinates[slot] = coordinate;
        return start;
    }

    private void collect(View view, int x, int y, int z, int from, int to) {
        long[] masks = this.masks;
        for (int i = from; i < to; i++) {
            long bits = masks[x + i] & masks[y + i] & masks[z + i];
            while (bits != 0) {
                view.add(((i - from) << 6) + Long.numberOfTrailingZeros(bits));
                bits &= bits - 1;
            }
        }
    }

    private static final class View implements ObjectListIterator<Object> {

        private Object[] items = new Object[0];
        private int[] indices = new int[8];
        private int size;
        private int position;

        void reset(Object[] items) {
            this.items = items;
            this.size = 0;
            this.position = 0;
            if (this.indices.length < items.length) {
                this.indices = new int[items.length];
            }
        }

        void add(int index) {
            this.indices[this.size++] = index;
        }

        @Override
        public boolean hasNext() {
            return this.position < this.size;
        }

        @Override
        public Object next() {
            if (this.position >= this.size) {
                throw new NoSuchElementException();
            }
            return this.items[this.indices[this.position++]];
        }

        @Override
        public boolean hasPrevious() {
            return this.position > 0;
        }

        @Override
        public Object previous() {
            if (this.position <= 0) {
                throw new NoSuchElementException();
            }
            return this.items[this.indices[--this.position]];
        }

        @Override
        public int nextIndex() {
            return this.position;
        }

        @Override
        public int previousIndex() {
            return this.position - 1;
        }

        @Override
        public int back(int n) {
            int moved = Math.min(Math.max(n, 0), this.position);
            this.position -= moved;
            return moved;
        }

        @Override
        public int skip(int n) {
            int moved = Math.min(Math.max(n, 0), this.size - this.position);
            this.position += moved;
            return moved;
        }
    }
}
