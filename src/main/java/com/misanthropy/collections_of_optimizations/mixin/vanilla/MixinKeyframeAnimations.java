package com.misanthropy.collections_of_optimizations.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.misanthropy.collections_of_optimizations.CoOConfig;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Mixin(KeyframeAnimations.class)
public abstract class MixinKeyframeAnimations {

    @Unique
    private static final float COO$FADED_WEIGHT = 1.0E-6F;

    @WrapMethod(method = "animate", require = 0)
    private static void coo$leanAnimate(HierarchicalModel<?> model, AnimationDefinition definition, long accumulatedTime,
                                        float scale, Vector3f target, Operation<Void> original) {
        if (CoOConfig.vanillaSkipFadedKeyframeAnimations && Math.abs(scale) < COO$FADED_WEIGHT && coo$onlyAdditiveChannels(definition)) {
            return;
        }
        if (!CoOConfig.vanillaLeanKeyframeAnimation) {
            original.call(model, definition, accumulatedTime, scale, target);
            return;
        }

        float seconds = (float) accumulatedTime / 1000.0F;
        if (definition.looping()) {
            seconds %= definition.lengthInSeconds();
        }

        for (Map.Entry<String, List<AnimationChannel>> entry : definition.boneAnimations().entrySet()) {
            Optional<ModelPart> found = model.getAnyDescendantWithName(entry.getKey());
            if (found.isEmpty()) {
                continue;
            }

            ModelPart bone = found.get();
            List<AnimationChannel> channels = entry.getValue();
            for (int i = 0, channelCount = channels.size(); i < channelCount; i++) {
                AnimationChannel channel = channels.get(i);
                Keyframe[] keyframes = channel.keyframes();

                int low = 0;
                int span = keyframes.length;
                while (span > 0) {
                    int half = span / 2;
                    int probe = low + half;
                    if (seconds <= keyframes[probe].timestamp()) {
                        span = half;
                    } else {
                        low = probe + 1;
                        span -= half + 1;
                    }
                }

                int from = Math.max(0, low - 1);
                int to = Math.min(keyframes.length - 1, from + 1);
                Keyframe start = keyframes[from];
                Keyframe end = keyframes[to];
                float progress = to != from
                        ? Mth.clamp((seconds - start.timestamp()) / (end.timestamp() - start.timestamp()), 0.0F, 1.0F)
                        : 0.0F;

                end.interpolation().apply(target, progress, keyframes, from, to, scale);
                channel.target().apply(bone, target);
            }
        }
    }

    @Unique
    private static boolean coo$onlyAdditiveChannels(AnimationDefinition definition) {
        for (List<AnimationChannel> channels : definition.boneAnimations().values()) {
            for (int i = 0, channelCount = channels.size(); i < channelCount; i++) {
                AnimationChannel channel = channels.get(i);
                AnimationChannel.Target channelTarget = channel.target();
                if (channelTarget != AnimationChannel.Targets.POSITION
                        && channelTarget != AnimationChannel.Targets.ROTATION
                        && channelTarget != AnimationChannel.Targets.SCALE) {
                    return false;
                }
                for (Keyframe keyframe : channel.keyframes()) {
                    AnimationChannel.Interpolation interpolation = keyframe.interpolation();
                    if (interpolation != AnimationChannel.Interpolations.LINEAR
                            && interpolation != AnimationChannel.Interpolations.CATMULLROM) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
