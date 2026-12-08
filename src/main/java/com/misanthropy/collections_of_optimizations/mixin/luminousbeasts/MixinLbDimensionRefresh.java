package com.misanthropy.collections_of_optimizations.mixin.luminousbeasts;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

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
public abstract class MixinLbDimensionRefresh {

    @Redirect(
            method = "m_6075_",
            at = @At(value = "INVOKE", target = "m_6210_()V"),
            remap = false,
            require = 0
    )
    private void coo$skipUnchangedRefresh(@Coerce Entity self) {
        if (CoOConfig.luminousbeastsSkipRedundantDimensionRefresh) {
            EntityDimensions wanted = self.getDimensions(self.getPose());
            if (wanted.width == self.getBbWidth() && wanted.height == self.getBbHeight()) {
                return;
            }
        }
        self.refreshDimensions();
    }
}
