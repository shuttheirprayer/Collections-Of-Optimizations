package com.misanthropy.collections_of_optimizations.mixin.simplyswords;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.SimplySwordsOrphans;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.sweenus.simplyswords.world.BloodStainManager;
import net.sweenus.simplyswords.world.BloodwakeAbilityManager;
import net.sweenus.simplyswords.world.BrimstoneClaymoreAbilityManager;
import net.sweenus.simplyswords.world.CaelestisBreachManager;
import net.sweenus.simplyswords.world.DevourerStainManager;
import net.sweenus.simplyswords.world.EmberlashSmoulderVisualManager;
import net.sweenus.simplyswords.world.FlamewindVisualManager;
import net.sweenus.simplyswords.world.FrostfallIceSpikeFieldManager;
import net.sweenus.simplyswords.world.GloamStainManager;
import net.sweenus.simplyswords.world.HearthflameAbilityManager;
import net.sweenus.simplyswords.world.IcewhisperCometManager;
import net.sweenus.simplyswords.world.ImplicitStatusVisualManager;
import net.sweenus.simplyswords.world.IonboundStormscaleAbilityManager;
import net.sweenus.simplyswords.world.LivyatanWaveManager;
import net.sweenus.simplyswords.world.MagibladeAbilityManager;
import net.sweenus.simplyswords.world.RevivalCandleVisualManager;
import net.sweenus.simplyswords.world.SoulkeeperLanternManager;
import net.sweenus.simplyswords.world.SoulrenderMarkVisualManager;
import net.sweenus.simplyswords.world.SoulstalkerAbilityManager;
import net.sweenus.simplyswords.world.StormscaleLightningRodManager;
import net.sweenus.simplyswords.world.WatcherAbilityManager;
import net.sweenus.simplyswords.world.WhisperwindVisualManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = {
        BloodStainManager.class,
        BloodwakeAbilityManager.class,
        BrimstoneClaymoreAbilityManager.class,
        CaelestisBreachManager.class,
        DevourerStainManager.class,
        EmberlashSmoulderVisualManager.class,
        FlamewindVisualManager.class,
        FrostfallIceSpikeFieldManager.class,
        GloamStainManager.class,
        HearthflameAbilityManager.class,
        IcewhisperCometManager.class,
        ImplicitStatusVisualManager.class,
        IonboundStormscaleAbilityManager.class,
        LivyatanWaveManager.class,
        MagibladeAbilityManager.class,
        RevivalCandleVisualManager.class,
        SoulkeeperLanternManager.class,
        SoulrenderMarkVisualManager.class,
        SoulstalkerAbilityManager.class,
        StormscaleLightningRodManager.class,
        WatcherAbilityManager.class,
        WhisperwindVisualManager.class
}, remap = false)
public abstract class MixinSSOrphanScans {

    @WrapOperation(
            method = {
                    "purgeOrphans", "purgeOrphanVisuals", "purgeOrphanMarkers", "purgeOrphanSpikeVisuals",
                    "purgeOrphanCometVisuals", "purgeOrphanBats", "purgeOrphanSlashes", "tickWorld", "cleanupOwnerOrphans"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getAllEntities()Ljava/lang/Iterable;", remap = true),
            remap = false,
            require = 0
    )
    private static Iterable<Entity> coo$skipEmptySweep(ServerLevel level, Operation<Iterable<Entity>> original) {
        if (CoOConfig.simplyswordsSkipEmptyOrphanScans && SimplySwordsOrphans.absent(level, MixinSSOrphanScans.class)) {
            return List.of();
        }
        return original.call(level);
    }
}
