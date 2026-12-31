package com.misanthropy.collections_of_optimizations.core;

import net.minecraft.server.level.ServerLevel;
import net.sweenus.simplyswords.entity.BloodStainVisualEntity;
import net.sweenus.simplyswords.entity.BloodwakeBladeVisualEntity;
import net.sweenus.simplyswords.entity.BrimstoneClaymoreVisualEntity;
import net.sweenus.simplyswords.entity.CaelestisBreachVisualEntity;
import net.sweenus.simplyswords.entity.EmberlashSmoulderVisualEntity;
import net.sweenus.simplyswords.entity.FlameSeedVisualEntity;
import net.sweenus.simplyswords.entity.FrostfallIceSpikeVisualEntity;
import net.sweenus.simplyswords.entity.FurnaceChainVisualEntity;
import net.sweenus.simplyswords.entity.IcewhisperCometVisualEntity;
import net.sweenus.simplyswords.entity.ImplicitStatusVisualEntity;
import net.sweenus.simplyswords.entity.IonboundStormscaleVisualEntity;
import net.sweenus.simplyswords.entity.LivyatanWaveVisualEntity;
import net.sweenus.simplyswords.entity.MagibladeWardenHeadVisualEntity;
import net.sweenus.simplyswords.entity.RevivalCandleVisualEntity;
import net.sweenus.simplyswords.entity.SoulkeeperLanternVisualEntity;
import net.sweenus.simplyswords.entity.SoulrenderMarkVisualEntity;
import net.sweenus.simplyswords.entity.SoulstalkerStrideEntity;
import net.sweenus.simplyswords.entity.StormscaleRodVisualEntity;
import net.sweenus.simplyswords.entity.WatcherBatEntity;
import net.sweenus.simplyswords.entity.WhisperwindSlashVisualEntity;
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

public final class SimplySwordsOrphans {

    private SimplySwordsOrphans() {}

    public static boolean absent(ServerLevel level, Class<?> manager) {
        if (manager == BloodStainManager.class
                || manager == DevourerStainManager.class
                || manager == GloamStainManager.class) {
            return EntityPresence.skipTracked(level, BloodStainVisualEntity.class);
        }
        if (manager == BloodwakeAbilityManager.class) {
            return EntityPresence.skipTracked(level, LivyatanWaveVisualEntity.class)
                    && EntityPresence.skipTracked(level, BloodwakeBladeVisualEntity.class);
        }
        if (manager == BrimstoneClaymoreAbilityManager.class) {
            return EntityPresence.skipTracked(level, BrimstoneClaymoreVisualEntity.class);
        }
        if (manager == CaelestisBreachManager.class) {
            return EntityPresence.skipTracked(level, CaelestisBreachVisualEntity.class);
        }
        if (manager == EmberlashSmoulderVisualManager.class) {
            return EntityPresence.skipTracked(level, EmberlashSmoulderVisualEntity.class);
        }
        if (manager == FlamewindVisualManager.class) {
            return EntityPresence.skipTracked(level, FlameSeedVisualEntity.class);
        }
        if (manager == FrostfallIceSpikeFieldManager.class) {
            return EntityPresence.skipTracked(level, FrostfallIceSpikeVisualEntity.class);
        }
        if (manager == HearthflameAbilityManager.class) {
            return EntityPresence.skipTracked(level, FurnaceChainVisualEntity.class);
        }
        if (manager == IcewhisperCometManager.class) {
            return EntityPresence.skipTracked(level, IcewhisperCometVisualEntity.class);
        }
        if (manager == ImplicitStatusVisualManager.class) {
            return EntityPresence.skipTracked(level, ImplicitStatusVisualEntity.class);
        }
        if (manager == IonboundStormscaleAbilityManager.class) {
            return EntityPresence.skipTracked(level, IonboundStormscaleVisualEntity.class);
        }
        if (manager == LivyatanWaveManager.class) {
            return EntityPresence.skipTracked(level, LivyatanWaveVisualEntity.class);
        }
        if (manager == MagibladeAbilityManager.class) {
            return EntityPresence.skipTracked(level, MagibladeWardenHeadVisualEntity.class);
        }
        if (manager == RevivalCandleVisualManager.class) {
            return EntityPresence.skipTracked(level, RevivalCandleVisualEntity.class);
        }
        if (manager == SoulkeeperLanternManager.class) {
            return EntityPresence.skipTracked(level, SoulkeeperLanternVisualEntity.class);
        }
        if (manager == SoulrenderMarkVisualManager.class) {
            return EntityPresence.skipTracked(level, SoulrenderMarkVisualEntity.class);
        }
        if (manager == SoulstalkerAbilityManager.class) {
            return EntityPresence.skipTracked(level, SoulstalkerStrideEntity.class);
        }
        if (manager == StormscaleLightningRodManager.class) {
            return EntityPresence.skipTracked(level, StormscaleRodVisualEntity.class);
        }
        if (manager == WatcherAbilityManager.class) {
            return EntityPresence.skipTracked(level, WatcherBatEntity.class);
        }
        if (manager == WhisperwindVisualManager.class) {
            return EntityPresence.skipTracked(level, WhisperwindSlashVisualEntity.class);
        }
        return false;
    }
}
