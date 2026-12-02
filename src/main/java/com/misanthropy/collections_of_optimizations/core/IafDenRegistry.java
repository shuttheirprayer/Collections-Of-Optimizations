package com.misanthropy.collections_of_optimizations.core;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.Collections_of_optimizations;
import com.misanthropy.collections_of_optimizations.worldgen.iafden.IafDenPiece;
import com.misanthropy.collections_of_optimizations.worldgen.iafden.IafDenStructure;
import java.nio.file.Path;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class IafDenRegistry {

    public static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations/iafden");

    private static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, Collections_of_optimizations.MODID);
    private static final DeferredRegister<StructurePieceType> PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, Collections_of_optimizations.MODID);

    public static final RegistryObject<StructureType<IafDenStructure>> DEN_TYPE =
            STRUCTURE_TYPES.register("iaf_dragon_den", () -> () -> IafDenStructure.CODEC);
    public static final RegistryObject<StructurePieceType> DEN_PIECE_TYPE =
            PIECE_TYPES.register("iaf_dragon_den_piece", () -> (StructurePieceType.ContextlessType) IafDenPiece::new);

    private IafDenRegistry() {
    }

    public static void register() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        STRUCTURE_TYPES.register(bus);
        PIECE_TYPES.register(bus);
        bus.addListener(IafDenRegistry::addDenPack);
    }

    private static void addDenPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA || !isPortInstalled()) {
            return;
        }
        Path root = ModList.get().getModFileById(Collections_of_optimizations.MODID).getFile().findResource("iaf_dens");
        Pack pack = Pack.readMetaAndCreate(Collections_of_optimizations.MODID + ":iaf_dens", Component.literal("Ice and Fire dragon dens"), true,
                id -> new PathPackResources(id, root, true), PackType.SERVER_DATA, Pack.Position.TOP, PackSource.BUILT_IN);
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }

    public static boolean isPortActive() {
        return CoOConfig.iafdragonfixStructureDens && isPortInstalled();
    }

    private static boolean isPortInstalled() {
        if (portInstalled == null) {
            portInstalled = ModList.get().isLoaded("iceandfire") && !ModList.get().isLoaded("iafdragonfix");
            if (portInstalled) {
                try {
                    Class.forName("com.github.alexthe666.iceandfire.entity.EntityDragonBase",
                            false, IafDenRegistry.class.getClassLoader());
                } catch (Throwable throwable) {
                    portInstalled = false;
                    LOGGER.warn("Ice and Fire fork is being used (e.g. Community Edition) - "
                            + "dragon den generation disabled. Use the original Ice and Fire mod (which is recommended) to enable it.");
                }
            }
        }
        return portInstalled;
    }

    private static Boolean portInstalled;
}
