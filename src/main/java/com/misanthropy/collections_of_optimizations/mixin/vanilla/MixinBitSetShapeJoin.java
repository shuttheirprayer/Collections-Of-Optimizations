package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.core.ShapeRows;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.IndexMerger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.BitSet;

@Mixin(BitSetDiscreteVoxelShape.class)
public abstract class MixinBitSetShapeJoin {

    @Shadow
    @Final
    private BitSet storage;
    @Shadow
    private int xMin;
    @Shadow
    private int yMin;
    @Shadow
    private int zMin;
    @Shadow
    private int xMax;
    @Shadow
    private int yMax;
    @Shadow
    private int zMax;

    @WrapMethod(method = "join")
    private static BitSetDiscreteVoxelShape coo$joinRows(DiscreteVoxelShape first, DiscreteVoxelShape second, IndexMerger x, IndexMerger y, IndexMerger z, BooleanOp op, Operation<BitSetDiscreteVoxelShape> original) {
        if (!ShapeRows.ENABLED || z.size() - 1 > Long.SIZE || first.getSize(Direction.Axis.Z) > Long.SIZE || second.getSize(Direction.Axis.Z) > Long.SIZE) {
            return original.call(first, second, x, y, z, op);
        }
        ShapeRows rows = ShapeRows.join(first, coo$bits(first), second, coo$bits(second), x, y, z, op);
        if (rows == null) {
            return original.call(first, second, x, y, z, op);
        }
        BitSetDiscreteVoxelShape joined = new BitSetDiscreteVoxelShape(x.size() - 1, y.size() - 1, z.size() - 1);
        ((MixinBitSetShapeJoin) (Object) joined).coo$fill(rows);
        if (ShapeRows.VERIFY) {
            BitSetDiscreteVoxelShape expected = original.call(first, second, x, y, z, op);
            ShapeRows.checked(((MixinBitSetShapeJoin) (Object) expected).coo$holds(rows), first, second);
            return expected;
        }
        return joined;
    }

    @Unique
    private static long[] coo$bits(DiscreteVoxelShape shape) {
        return shape instanceof BitSetDiscreteVoxelShape ? ((MixinBitSetShapeJoin) (Object) shape).storage.toLongArray() : null;
    }

    @Unique
    private void coo$fill(ShapeRows rows) {
        this.storage.or(BitSet.valueOf(rows.cells));
        this.xMin = rows.xMin;
        this.yMin = rows.yMin;
        this.zMin = rows.zMin;
        this.xMax = rows.xMax;
        this.yMax = rows.yMax;
        this.zMax = rows.zMax;
    }

    @Unique
    private boolean coo$holds(ShapeRows rows) {
        return this.storage.equals(BitSet.valueOf(rows.cells))
                && this.xMin == rows.xMin && this.yMin == rows.yMin && this.zMin == rows.zMin
                && this.xMax == rows.xMax && this.yMax == rows.yMax && this.zMax == rows.zMax;
    }
}
