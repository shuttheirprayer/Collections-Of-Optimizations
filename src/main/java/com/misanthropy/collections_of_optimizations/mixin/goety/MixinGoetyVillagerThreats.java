package com.misanthropy.collections_of_optimizations.mixin.goety;

import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.entities.boss.Vizier;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileGolem;
import com.Polarice3.Goety.common.entities.hostile.illagers.HuntingIllagerEntity;
import com.Polarice3.Goety.common.entities.hostile.illagers.Tormentor;
import com.Polarice3.Goety.common.entities.hostile.illagers.Trampler;
import com.Polarice3.Goety.common.events.ModEvents;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(value = ModEvents.class, remap = false)
public abstract class MixinGoetyVillagerThreats {

    @Unique
    private static final Predicate<LivingEntity> coo$threat = entity -> entity instanceof HuntingIllagerEntity
            || entity instanceof RaiderServant
            || entity instanceof Tormentor
            || entity instanceof HostileGolem
            || entity instanceof Trampler
            || entity instanceof Vizier;

    @ModifyArg(
            method = "LivingEffects",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/memory/NearestVisibleLivingEntities;findAll(Ljava/util/function/Predicate;)Ljava/lang/Iterable;", remap = true),
            require = 0
    )
    private static Predicate<LivingEntity> coo$typeBeforeSight(Predicate<LivingEntity> any) {
        return CoOConfig.goetyVillagerThreatFilter ? coo$threat : any;
    }
}
