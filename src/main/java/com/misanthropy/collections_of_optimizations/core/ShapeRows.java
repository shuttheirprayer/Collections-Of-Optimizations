package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.IndexMerger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.atomic.AtomicInteger;

public final class ShapeRows {

    public static final boolean ENABLED = EarlySwitch.read("vanilla", "joinShapesByRow", true);
    public static final boolean VERIFY = Boolean.getBoolean("coo.verifyShapeJoin");

    private static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations");
    private static final AtomicInteger CHECKED = new AtomicInteger();
    private static final AtomicInteger WRONG = new AtomicInteger();

    public long[] cells;
    public int xMin = Integer.MAX_VALUE;
    public int yMin = Integer.MAX_VALUE;
    public int zMin = Integer.MAX_VALUE;
    public int xMax = Integer.MIN_VALUE + 1;
    public int yMax = Integer.MIN_VALUE + 1;
    public int zMax = Integer.MIN_VALUE + 1;

    private ShapeRows() {
    }

    public static ShapeRows join(DiscreteVoxelShape first, long[] firstBits, DiscreteVoxelShape second, long[] secondBits, IndexMerger x, IndexMerger y, IndexMerger z, BooleanOp op) {
        Axis xs = Axis.of(x);
        Axis ys = Axis.of(y);
        Axis zs = Axis.of(z);
        if (xs == null || ys == null || zs == null) {
            return null;
        }
        long onlyFirst = op.apply(true, false) ? -1L : 0L;
        long onlySecond = op.apply(false, true) ? -1L : 0L;
        long both = op.apply(true, true) ? -1L : 0L;
        int depth = zs.count;
        ShapeRows result = new ShapeRows();
        long[] cells = new long[(xs.count * ys.count * depth + 63) >>> 6];
        Side a = new Side(first, firstBits, ys.first, zs.first, depth);
        Side b = new Side(second, secondBits, ys.second, zs.second, depth);
        long used = 0L;
        int at = 0;
        for (int i = 0; i < xs.count; i++) {
            long[] rowsA = a.slice(xs.first[i], ys.count);
            long[] rowsB = b.slice(xs.second[i], ys.count);
            boolean any = false;
            for (int j = 0; j < ys.count; j++, at += depth) {
                long rowA = rowsA[j];
                long rowB = rowsB[j];
                long row = rowA & ~rowB & onlyFirst | rowB & ~rowA & onlySecond | rowA & rowB & both;
                if (row == 0L) {
                    continue;
                }
                any = true;
                used |= row;
                result.yMin = Math.min(result.yMin, j);
                result.yMax = Math.max(result.yMax, j + 1);
                int word = at >>> 6;
                int shift = at & 63;
                cells[word] |= row << shift;
                if (shift != 0) {
                    long rest = row >>> (64 - shift);
                    if (rest != 0L) {
                        cells[word + 1] |= rest;
                    }
                }
            }
            if (any) {
                result.xMin = Math.min(result.xMin, i);
                result.xMax = i + 1;
            }
        }
        if (used != 0L) {
            result.zMin = Long.numberOfTrailingZeros(used);
            result.zMax = 64 - Long.numberOfLeadingZeros(used);
        }
        result.cells = cells;
        return result;
    }

    public static void checked(boolean same, DiscreteVoxelShape first, DiscreteVoxelShape second) {
        int count = CHECKED.incrementAndGet();
        if (!same && WRONG.incrementAndGet() <= 20) {
            LOGGER.error("Joining shapes by row gave a different shape for {} by {} by {} and {} by {} by {}",
                    first.getXSize(), first.getYSize(), first.getZSize(), second.getXSize(), second.getYSize(), second.getZSize());
        }
        if (count % 10000 == 0) {
            LOGGER.info("Joined {} shapes both ways, {} differ", count, WRONG.get());
        }
    }

    private static final class Axis implements IndexMerger.IndexConsumer {

        private final int[] first;
        private final int[] second;
        private int count;

        private Axis(int size) {
            this.first = new int[size];
            this.second = new int[size];
        }

        private static Axis of(IndexMerger merger) {
            int size = merger.size() - 1;
            if (size < 0) {
                return null;
            }
            Axis axis = new Axis(size);
            return merger.forMergedIndexes(axis) && axis.count == size ? axis : null;
        }

        @Override
        public boolean merge(int inFirst, int inSecond, int merged) {
            if (merged != this.count || merged >= this.first.length) {
                return false;
            }
            this.first[merged] = inFirst;
            this.second[merged] = inSecond;
            this.count++;
            return true;
        }
    }

    private static final class Side {

        private final DiscreteVoxelShape shape;
        private final long[] bits;
        private final int xSize;
        private final int ySize;
        private final int zSize;
        private final int[] ys;
        private final int[] zs;
        private final int depth;
        private final boolean straight;
        private final long[] rows;
        private int x = -1;

        private Side(DiscreteVoxelShape shape, long[] bits, int[] ys, int[] zs, int depth) {
            this.shape = shape;
            this.bits = bits;
            this.xSize = shape.getSize(Direction.Axis.X);
            this.ySize = shape.getSize(Direction.Axis.Y);
            this.zSize = shape.getSize(Direction.Axis.Z);
            this.ys = ys;
            this.zs = zs;
            this.depth = depth;
            this.rows = new long[ys.length];
            boolean straight = depth == this.zSize;
            for (int k = 0; straight && k < depth; k++) {
                straight = zs[k] == k;
            }
            this.straight = straight;
        }

        private long[] slice(int x, int count) {
            if (x < 0 || x >= this.xSize) {
                x = -1;
            }
            if (x == this.x) {
                return this.rows;
            }
            this.x = x;
            for (int j = 0; j < count; j++) {
                int y = this.ys[j];
                if (j > 0 && y == this.ys[j - 1]) {
                    this.rows[j] = this.rows[j - 1];
                } else {
                    this.rows[j] = x < 0 || y < 0 || y >= this.ySize ? 0L : this.spread(this.row(x, y));
                }
            }
            return this.rows;
        }

        private long row(int x, int y) {
            if (this.bits == null) {
                long row = 0L;
                for (int k = 0; k < this.zSize; k++) {
                    if (this.shape.isFullWide(x, y, k)) {
                        row |= 1L << k;
                    }
                }
                return row;
            }
            int at = (x * this.ySize + y) * this.zSize;
            int word = at >>> 6;
            int shift = at & 63;
            if (word >= this.bits.length) {
                return 0L;
            }
            long row = this.bits[word] >>> shift;
            if (shift + this.zSize > 64 && word + 1 < this.bits.length) {
                row |= this.bits[word + 1] << (64 - shift);
            }
            return this.zSize == 64 ? row : row & (1L << this.zSize) - 1L;
        }

        private long spread(long row) {
            if (this.straight || row == 0L) {
                return row;
            }
            long wide = 0L;
            for (int k = 0; k < this.depth; k++) {
                int z = this.zs[k];
                if (z >= 0 && z < this.zSize) {
                    wide |= (row >>> z & 1L) << k;
                }
            }
            return wide;
        }
    }
}
