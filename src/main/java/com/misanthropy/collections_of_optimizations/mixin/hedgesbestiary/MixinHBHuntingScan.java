package com.misanthropy.collections_of_optimizations.mixin.hedgesbestiary;

import com.hedge.hedges_bestiary.entity.types.HBTamableAnimal;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(NearestAttackableTargetGoal.class)
public abstract class MixinHBHuntingScan extends TargetGoal {

    @Shadow
    @Final
    protected Class<? extends LivingEntity> targetType;

    @Unique
    private int coo$skippedScans;

    protected MixinHBHuntingScan(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @WrapMethod(method = "canUse", require = 0)
    private boolean coo$slowHuntingScan(Operation<Boolean> original) {
        int slowdown = CoOConfig.hedgesbestiaryHuntingScanSlowdown;
        if (slowdown > 1 && this.targetType == LivingEntity.class && this.mob instanceof HBTamableAnimal
                && ++this.coo$skippedScans < slowdown) {
            return false;
        }
        boolean found = original.call();
        this.coo$skippedScans = found ? slowdown : 0;
        return found;
    }
}
