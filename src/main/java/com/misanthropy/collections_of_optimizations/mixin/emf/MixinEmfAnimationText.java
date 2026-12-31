package com.misanthropy.collections_of_optimizations.mixin.emf;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.misanthropy.collections_of_optimizations.core.EmfText;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import traben.entity_model_features.models.jem_objects.EMFJemData;
import traben.entity_model_features.models.jem_objects.EMFPartData;

import java.util.regex.Pattern;

@Mixin(value = EMFJemData.class, remap = false)
public abstract class MixinEmfAnimationText {
    @Shadow @Final private static Pattern WHITESPACE;
    @Shadow @Final private static Pattern THIS;
    @Shadow @Final private static Pattern PART;

    @Inject(method = "processAnimAndKeyString", at = @At("HEAD"), cancellable = true, require = 0)
    private static void coo$animationText(EMFPartData data, String text, CallbackInfoReturnable<String> cir) {
        if ((!CoOConfig.emfStripSpaces && !CoOConfig.emfSkipTokens) || !((Object) data instanceof EmfText.Part part)) {
            return;
        }
        String value = CoOConfig.emfStripSpaces ? EmfText.strip(text) : WHITESPACE.matcher(text.trim()).replaceAll("");
        cir.setReturnValue(EmfText.replace(value, data.id, part.coo$originalPart(), data.part, THIS, PART, CoOConfig.emfSkipTokens));
    }
}
