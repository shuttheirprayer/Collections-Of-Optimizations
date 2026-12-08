package com.misanthropy.collections_of_optimizations.mixin.simplyswords;

import com.misanthropy.collections_of_optimizations.core.SwarmBeeCount;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.sweenus.simplyswords.entity.SimplySwordsBeeEntity", remap = false)
public abstract class MixinSSBeeCount extends Bee {

    protected MixinSSBeeCount(EntityType<? extends Bee> type, Level level) {
        super(type, level);
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!this.level().isClientSide() && this.level() instanceof SwarmBeeCount count) {
            count.coo$addSwarmBees(1);
        }
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (!this.level().isClientSide() && this.level() instanceof SwarmBeeCount count) {
            count.coo$addSwarmBees(-1);
        }
    }
}
