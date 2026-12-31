package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.misanthropy.collections_of_optimizations.core.EntityPresence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityLookup;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.LevelEntityGetterAdapter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Level.class)
public abstract class MixinLevelEntityPresence implements EntityPresence.Holder {

    @Shadow
    protected abstract LevelEntityGetter<Entity> getEntities();

    @Override
    public EntityPresence coo$entityPresence() {
        LevelEntityGetter<Entity> getter = getEntities();
        if (getter == null || getter.getClass() != LevelEntityGetterAdapter.class) {
            return null;
        }
        EntityLookup<Entity> visible = ((LevelEntityGetterAdapter<Entity>) getter).visibleEntities;
        return visible instanceof EntityPresence.Holder holder && visible.getClass() == EntityLookup.class
                ? holder.coo$entityPresence() : null;
    }
}
