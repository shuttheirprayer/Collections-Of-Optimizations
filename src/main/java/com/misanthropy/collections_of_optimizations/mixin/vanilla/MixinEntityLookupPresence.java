package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.misanthropy.collections_of_optimizations.core.EntityPresence;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityLookup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLookup.class)
public abstract class MixinEntityLookupPresence implements EntityPresence.Holder {

    @Shadow @Final private Int2ObjectMap<?> byId;
    @Unique private final EntityPresence coo$presence = new EntityPresence();

    @ModifyExpressionValue(method = "add", at = @At(value = "INVOKE", target = "Ljava/util/Map;containsKey(Ljava/lang/Object;)Z", remap = false), require = 0)
    private boolean coo$accepted(boolean duplicate) {
        if (duplicate) coo$presence.ambiguousMembership();
        return duplicate;
    }

    @ModifyExpressionValue(method = "add", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;put(ILjava/lang/Object;)Ljava/lang/Object;", remap = false), require = 0)
    private Object coo$inserted(Object previous, EntityAccess entity) {
        if (previous instanceof EntityAccess displaced) {
            coo$presence.ambiguousMembership();
            coo$presence.track(displaced, -1);
        }
        coo$presence.track(entity, 1);
        return previous;
    }

    @ModifyExpressionValue(method = "remove", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;remove(I)Ljava/lang/Object;", remap = false), require = 0)
    private Object coo$removed(Object previous, EntityAccess entity) {
        if (previous != entity) coo$presence.ambiguousMembership();
        if (previous instanceof EntityAccess removed) {
            coo$presence.track(removed, -1);
        }
        return previous;
    }

    @Override
    public EntityPresence coo$entityPresence() {
        return coo$presence.checked(byId);
    }
}
