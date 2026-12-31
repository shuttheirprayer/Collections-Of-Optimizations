package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;

@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServerJoinArea {
    @Unique
    private static final TicketType<ChunkPos> COO$JOIN_AREA = TicketType.create("coo_join_area", Comparator.comparingLong(ChunkPos::toLong), 600);

    @Inject(method = "prepareLevels", at = @At("HEAD"), require = 0)
    private void coo$askForJoinArea(ChunkProgressListener listener, CallbackInfo ci) {
        MinecraftServer server = (MinecraftServer) (Object) this;
        if (!CoOConfig.vanillaJoinArea || !(server instanceof IntegratedServer)) {
            return;
        }
        try {
            CompoundTag player = server.getWorldData().getLoadedPlayerTag();
            if (player == null || !player.contains("Pos", Tag.TAG_LIST) || !player.contains("Dimension")) {
                return;
            }
            ListTag position = player.getList("Pos", Tag.TAG_DOUBLE);
            ResourceKey<Level> dimension = DimensionType.parseLegacy(new Dynamic<>(NbtOps.INSTANCE, player.get("Dimension"))).result().orElse(null);
            ServerLevel level = dimension == null ? null : server.getLevel(dimension);
            double x = position.getDouble(0);
            double z = position.getDouble(2);
            if (level == null || position.size() != 3 || !Double.isFinite(x) || !Double.isFinite(z) || !Level.isInSpawnableBounds(BlockPos.containing(x, 0, z))) {
                return;
            }
            int centerX = Mth.floor(x) >> 4;
            int centerZ = Mth.floor(z) >> 4;
            int distance = Mth.clamp(Minecraft.getInstance().options.renderDistance().get(), 2, 32);
            for (int ring = 0; ring <= distance; ring++) {
                for (int dx = -ring; dx <= ring; dx++) {
                    int step = Math.abs(dx) == ring ? 1 : 2 * ring;
                    for (int dz = -ring; dz <= ring; dz += step) {
                        ChunkPos pos = new ChunkPos(centerX + dx, centerZ + dz);
                        level.getChunkSource().addRegionTicket(COO$JOIN_AREA, pos, 0, pos);
                    }
                }
            }
        } catch (RuntimeException e) {
            LogUtils.getLogger().warn("[CoO] Could not load the area around the player early", e);
        }
    }
}
