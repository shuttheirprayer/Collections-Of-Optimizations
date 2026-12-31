package com.misanthropy.collections_of_optimizations.mixin.naturesaura;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "de.ellpeck.naturesaura.events.ClientEvents", priority = 1500, remap = false)
public abstract class MixinHiddenAuraHud {
    @Unique private int coo$hidden;

    @TargetHandler(mixin = "net.llenzzz.covenant_of_the_seven.mixin.naturesaura.ClientEventsMixin", name = "disableCacheRendering", prefix = "redirect")
    @ModifyReturnValue(method = "@MixinSquared:Handler", at = @At("RETURN"), require = 0, remap = false)
    private boolean coo$cacheHidden(boolean hidden) {
        return coo$observe(hidden, 1);
    }

    @TargetHandler(mixin = "net.llenzzz.covenant_of_the_seven.mixin.naturesaura.ClientEventsMixin", name = "disableEyeRendering", prefix = "redirect")
    @ModifyReturnValue(method = "@MixinSquared:Handler", at = @At("RETURN"), require = 0, remap = false)
    private boolean coo$eyeHidden(boolean hidden) {
        return coo$observe(hidden, 2);
    }

    @TargetHandler(mixin = "net.llenzzz.covenant_of_the_seven.mixin.naturesaura.ClientEventsMixin", name = "disableOcularRendering", prefix = "redirect")
    @ModifyReturnValue(method = "@MixinSquared:Handler", at = @At("RETURN"), require = 0, remap = false)
    private boolean coo$ocularHidden(boolean hidden) {
        return coo$observe(hidden, 4);
    }

    @Unique
    private boolean coo$observe(boolean hidden, int bit) {
        if (hidden != ((coo$hidden & bit) != 0)) coo$hidden ^= bit;
        return hidden;
    }

    @Inject(
            method = "onClientTick",
            at = @At(value = "INVOKE", ordinal = 0, target = "Lde/ellpeck/naturesaura/Helper;getEquippedItem(Ljava/util/function/Predicate;Lnet/minecraft/world/entity/player/Player;Z)Lnet/minecraft/world/item/ItemStack;"),
            cancellable = true, require = 0
    )
    private void coo$skipHiddenSearches(TickEvent.ClientTickEvent event, CallbackInfo ci) {
        if (coo$hidden == 7 && CoOConfig.naturesauraSkipHiddenHudLookups) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null && level.getGameTime() % 20L != 0) ci.cancel();
        }
    }
}
