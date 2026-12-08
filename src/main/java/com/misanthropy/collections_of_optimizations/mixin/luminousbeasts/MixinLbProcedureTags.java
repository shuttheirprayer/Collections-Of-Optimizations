package com.misanthropy.collections_of_optimizations.mixin.luminousbeasts;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.ConstantLocations;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
        "net.mcreator.luminousbeasts.procedures.TreeEntTick1Procedure",
        "net.mcreator.luminousbeasts.procedures.RareTreeEntTickProcedure",
        "net.mcreator.luminousbeasts.procedures.GildedEntOnEntityTickUpdateProcedure",
        "net.mcreator.luminousbeasts.procedures.IsInBoatProcedure"
}, remap = false)
public abstract class MixinLbProcedureTags {

    @Redirect(
            method = {
                    "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
                    "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V"
            },
            at = @At(value = "NEW", target = "(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"),
            require = 0
    )
    private static ResourceLocation coo$reuseLocation(String id) {
        return CoOConfig.luminousbeastsCacheProcedureTags ? ConstantLocations.of(id) : new ResourceLocation(id);
    }

    @Redirect(
            method = {
                    "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
                    "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/tags/BlockTags;create(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/tags/TagKey;"
            ),
            require = 0
    )
    private static TagKey<Block> coo$reuseBlockTag(ResourceLocation id) {
        return CoOConfig.luminousbeastsCacheProcedureTags ? ConstantLocations.tag(Registries.BLOCK, id) : BlockTags.create(id);
    }

    @Redirect(
            method = {
                    "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
                    "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/tags/TagKey;m_203882_(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/tags/TagKey;"
            ),
            require = 0
    )
    private static <T> TagKey<T> coo$reuseTag(ResourceKey<? extends Registry<T>> registry, ResourceLocation id) {
        return CoOConfig.luminousbeastsCacheProcedureTags ? ConstantLocations.tag(registry, id) : TagKey.create(registry, id);
    }
}
