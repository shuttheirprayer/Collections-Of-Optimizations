package com.misanthropy.collections_of_optimizations.mixin.luminousbeasts;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.ConstantLocations;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
        "net.mcreator.luminousbeasts.entity.model.AlbinoMothModel",
        "net.mcreator.luminousbeasts.entity.model.AridYetiModel",
        "net.mcreator.luminousbeasts.entity.model.BabyPhoenixModel",
        "net.mcreator.luminousbeasts.entity.model.BabyWindPhoenixModel",
        "net.mcreator.luminousbeasts.entity.model.BasaltExecutionerModel",
        "net.mcreator.luminousbeasts.entity.model.BoggedBoneStalkerModel",
        "net.mcreator.luminousbeasts.entity.model.BoggedShadowModel",
        "net.mcreator.luminousbeasts.entity.model.BoneStalkerModel",
        "net.mcreator.luminousbeasts.entity.model.CherryTreeEntModel",
        "net.mcreator.luminousbeasts.entity.model.CoralSeaViperModel",
        "net.mcreator.luminousbeasts.entity.model.CrimsonMushlinKingModel",
        "net.mcreator.luminousbeasts.entity.model.EmberModel",
        "net.mcreator.luminousbeasts.entity.model.FrigidGatorModel",
        "net.mcreator.luminousbeasts.entity.model.GildedEntModel",
        "net.mcreator.luminousbeasts.entity.model.GoldenHermitKingModel",
        "net.mcreator.luminousbeasts.entity.model.HermitKingModel",
        "net.mcreator.luminousbeasts.entity.model.HorselessHeadsmanModel",
        "net.mcreator.luminousbeasts.entity.model.LuminousMothModel",
        "net.mcreator.luminousbeasts.entity.model.MummyModel",
        "net.mcreator.luminousbeasts.entity.model.PhoenixModel",
        "net.mcreator.luminousbeasts.entity.model.PiglinExecutionerModel",
        "net.mcreator.luminousbeasts.entity.model.PumpkinMinionModel",
        "net.mcreator.luminousbeasts.entity.model.RedMummyModel",
        "net.mcreator.luminousbeasts.entity.model.SandCrabModel",
        "net.mcreator.luminousbeasts.entity.model.ScarecrowMinionModel",
        "net.mcreator.luminousbeasts.entity.model.SeaViperModel",
        "net.mcreator.luminousbeasts.entity.model.ShadowModel",
        "net.mcreator.luminousbeasts.entity.model.SoulEmberModel",
        "net.mcreator.luminousbeasts.entity.model.SoulFurnaceModel",
        "net.mcreator.luminousbeasts.entity.model.TamedShadowModel",
        "net.mcreator.luminousbeasts.entity.model.TheFurnaceModel",
        "net.mcreator.luminousbeasts.entity.model.TheScarecrowModel",
        "net.mcreator.luminousbeasts.entity.model.TreeEntModel",
        "net.mcreator.luminousbeasts.entity.model.VileGatorModel",
        "net.mcreator.luminousbeasts.entity.model.WarpedMushlinKingModel",
        "net.mcreator.luminousbeasts.entity.model.WindPhoenixModel",
        "net.mcreator.luminousbeasts.entity.model.WitchDoctorModel",
        "net.mcreator.luminousbeasts.entity.model.WoodlandWitchDoctorModel",
        "net.mcreator.luminousbeasts.entity.model.YetiModel"
}, remap = false)
public abstract class MixinLbGeoModelLocations {

    @Redirect(
            method = {"getModelResource", "getTextureResource", "getAnimationResource"},
            at = @At(value = "NEW", target = "(Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"),
            require = 0
    )
    private ResourceLocation coo$reuseLocation(String namespace, String path) {
        return CoOConfig.luminousbeastsReuseModelLocations
                ? ConstantLocations.of(namespace, path)
                : new ResourceLocation(namespace, path);
    }
}
