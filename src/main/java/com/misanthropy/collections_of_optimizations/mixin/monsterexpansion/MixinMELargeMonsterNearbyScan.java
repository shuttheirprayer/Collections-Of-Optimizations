package com.misanthropy.collections_of_optimizations.mixin.monsterexpansion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.saksolm.monsterexpansion.entity.custom.AbstractLargeMonster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = AbstractLargeMonster.class, remap = false)
public abstract class MixinMELargeMonsterNearbyScan {

    @WrapOperation(method = "m_8119_", require = 0, remap = false,
            at = @At(value = "INVOKE", ordinal = 0, remap = false,
                    target = "Lnet/minecraft/world/level/Level;m_45976_(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private <T extends Entity> List<T> coo$skipUnreadNearbyScan(Level level, Class<T> type, AABB box, Operation<List<T>> original) {
        if (CoOConfig.monsterexpansionSkipUnreadNearbyScan) {
            return List.of();
        }
        return original.call(level, type, box);
    }
}
