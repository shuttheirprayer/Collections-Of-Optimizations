package com.misanthropy.collections_of_optimizations.mixin.luminousbeasts;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.SharedRawAnimations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import software.bernie.geckolib.core.animation.RawAnimation;

@Pseudo
@Mixin(targets = {
        "net.mcreator.luminousbeasts.entity.AlbinoMothEntity",
        "net.mcreator.luminousbeasts.entity.AridYetiEntity",
        "net.mcreator.luminousbeasts.entity.BabyPhoenixEntity",
        "net.mcreator.luminousbeasts.entity.BabyWindPhoenixEntity",
        "net.mcreator.luminousbeasts.entity.BasaltExecutionerEntity",
        "net.mcreator.luminousbeasts.entity.BoggedBoneStalkerEntity",
        "net.mcreator.luminousbeasts.entity.BoggedShadowEntity",
        "net.mcreator.luminousbeasts.entity.BoneStalkerEntity",
        "net.mcreator.luminousbeasts.entity.CherryTreeEntEntity",
        "net.mcreator.luminousbeasts.entity.CoralSeaViperEntity",
        "net.mcreator.luminousbeasts.entity.CrimsonMushlinKingEntity",
        "net.mcreator.luminousbeasts.entity.EmberEntity",
        "net.mcreator.luminousbeasts.entity.FrigidGatorEntity",
        "net.mcreator.luminousbeasts.entity.GildedEntEntity",
        "net.mcreator.luminousbeasts.entity.GoldenHermitKingEntity",
        "net.mcreator.luminousbeasts.entity.HermitKingEntity",
        "net.mcreator.luminousbeasts.entity.HorselessHeadsmanEntity",
        "net.mcreator.luminousbeasts.entity.LuminousMothEntity",
        "net.mcreator.luminousbeasts.entity.MummyEntity",
        "net.mcreator.luminousbeasts.entity.PhoenixEntity",
        "net.mcreator.luminousbeasts.entity.PiglinExecutionerEntity",
        "net.mcreator.luminousbeasts.entity.PumpkinMinionEntity",
        "net.mcreator.luminousbeasts.entity.RedMummyEntity",
        "net.mcreator.luminousbeasts.entity.SandCrabEntity",
        "net.mcreator.luminousbeasts.entity.ScarecrowMinionEntity",
        "net.mcreator.luminousbeasts.entity.SeaViperEntity",
        "net.mcreator.luminousbeasts.entity.ShadowEntity",
        "net.mcreator.luminousbeasts.entity.SoulEmberEntity",
        "net.mcreator.luminousbeasts.entity.SoulFurnaceEntity",
        "net.mcreator.luminousbeasts.entity.TamedShadowEntity",
        "net.mcreator.luminousbeasts.entity.TheFurnaceEntity",
        "net.mcreator.luminousbeasts.entity.TheScarecrowEntity",
        "net.mcreator.luminousbeasts.entity.TreeEntEntity",
        "net.mcreator.luminousbeasts.entity.VileGatorEntity",
        "net.mcreator.luminousbeasts.entity.WarpedMushlinKingEntity",
        "net.mcreator.luminousbeasts.entity.WindPhoenixEntity",
        "net.mcreator.luminousbeasts.entity.WitchDoctorEntity",
        "net.mcreator.luminousbeasts.entity.WoodlandWitchDoctorEntity",
        "net.mcreator.luminousbeasts.entity.YetiEntity"
}, remap = false)
public abstract class MixinLbSharedAnimations {

    @Redirect(
            method = {"movementPredicate", "attackingPredicate", "procedurePredicate"},
            at = @At(value = "INVOKE", target = "Lsoftware/bernie/geckolib/core/animation/RawAnimation;begin()Lsoftware/bernie/geckolib/core/animation/RawAnimation;"),
            require = 0
    )
    private RawAnimation coo$sharedBuilder() {
        return CoOConfig.luminousbeastsShareAnimationBuilds ? SharedRawAnimations.BUILDER : RawAnimation.begin();
    }

    @Redirect(
            method = {"movementPredicate", "attackingPredicate", "procedurePredicate"},
            at = @At(value = "INVOKE", target = "Lsoftware/bernie/geckolib/core/animation/RawAnimation;thenLoop(Ljava/lang/String;)Lsoftware/bernie/geckolib/core/animation/RawAnimation;"),
            require = 0
    )
    private RawAnimation coo$sharedLoop(RawAnimation builder, String name) {
        return builder == SharedRawAnimations.BUILDER ? SharedRawAnimations.loop(name) : builder.thenLoop(name);
    }

    @Redirect(
            method = {"movementPredicate", "attackingPredicate", "procedurePredicate"},
            at = @At(value = "INVOKE", target = "Lsoftware/bernie/geckolib/core/animation/RawAnimation;thenPlay(Ljava/lang/String;)Lsoftware/bernie/geckolib/core/animation/RawAnimation;"),
            require = 0
    )
    private RawAnimation coo$sharedPlay(RawAnimation builder, String name) {
        return builder == SharedRawAnimations.BUILDER ? SharedRawAnimations.play(name) : builder.thenPlay(name);
    }
}
