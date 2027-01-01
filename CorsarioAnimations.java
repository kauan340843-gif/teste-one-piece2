package br.com.maresindomitos.animations;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class CorsarioAnimations {
    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.0F).looping()
            .addAnimation("right_leg", rot(
                    key(0.0F, 35.0F, 0.0F, 0.0F),
                    key(0.25F, 0.0F, 0.0F, 0.0F),
                    key(0.5F, -35.0F, 0.0F, 0.0F),
                    key(0.75F, 0.0F, 0.0F, 0.0F),
                    key(1.0F, 35.0F, 0.0F, 0.0F)))
            .addAnimation("left_leg", rot(
                    key(0.0F, -35.0F, 0.0F, 0.0F),
                    key(0.25F, 0.0F, 0.0F, 0.0F),
                    key(0.5F, 35.0F, 0.0F, 0.0F),
                    key(0.75F, 0.0F, 0.0F, 0.0F),
                    key(1.0F, -35.0F, 0.0F, 0.0F)))
            .addAnimation("right_arm", rot(
                    key(0.0F, -28.0F, 0.0F, 0.0F),
                    key(0.25F, 0.0F, 0.0F, 0.0F),
                    key(0.5F, 28.0F, 0.0F, 0.0F),
                    key(0.75F, 0.0F, 0.0F, 0.0F),
                    key(1.0F, -28.0F, 0.0F, 0.0F)))
            .addAnimation("left_arm", rot(
                    key(0.0F, 28.0F, 0.0F, 0.0F),
                    key(0.25F, 0.0F, 0.0F, 0.0F),
                    key(0.5F, -28.0F, 0.0F, 0.0F),
                    key(0.75F, 0.0F, 0.0F, 0.0F),
                    key(1.0F, 28.0F, 0.0F, 0.0F)))
            .addAnimation("body", rot(
                    key(0.0F, 4.0F, 4.0F, 0.0F),
                    key(0.5F, 4.0F, -4.0F, 0.0F),
                    key(1.0F, 4.0F, 4.0F, 0.0F)))
            .build();

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(3.0F).looping()
            .addAnimation("left_arm", rot(
                    key(0.0F, 0.0F, 0.0F, -3.0F),
                    key(1.5F, 3.0F, 0.0F, -7.0F),
                    key(3.0F, 0.0F, 0.0F, -3.0F)))
            .addAnimation("body", rot(
                    key(0.0F, 0.0F, 0.0F, 0.0F),
                    key(1.5F, 2.0F, 0.0F, 0.0F),
                    key(3.0F, 0.0F, 0.0F, 0.0F)))
            .build();

    public static final AnimationDefinition ATTACK = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("right_arm", rot(
                    key(0.0F, 0.0F, 0.0F, 0.0F),
                    key(0.2F, -150.0F, 25.0F, 15.0F),
                    key(0.35F, -40.0F, -30.0F, -10.0F),
                    key(0.45F, 10.0F, -40.0F, -10.0F),
                    key(0.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", rot(
                    key(0.0F, 0.0F, 0.0F, 0.0F),
                    key(0.2F, -5.0F, 28.0F, 0.0F),
                    key(0.35F, 15.0F, -30.0F, 0.0F),
                    key(0.7F, 0.0F, 0.0F, 0.0F)))
            .build();

    private static AnimationChannel rot(Keyframe... frames) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, frames);
    }

    private static Keyframe key(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z),
                AnimationChannel.Interpolations.CATMULLROM);
    }

    private CorsarioAnimations() {}
}
