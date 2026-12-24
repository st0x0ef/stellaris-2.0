package org.exodusstudio.stellaris.common.radiation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.utils.StellarisCodecs;
import org.joml.Vector3f;

import java.util.Random;

public record Mutation(Vector3f leftArmScale, Vector3f rightArmScale, Vector3f leftLegScale,
                       Vector3f rightLegScale, Vector3f headScale) {

    public static final float MAX_FACTOR = Stellaris.CONFIG.radiationConfig.maxMutationFactor;


    public static Mutation getDefaultMutation() {
        return new Mutation(
                new Vector3f(1f), new Vector3f(1f), new Vector3f(1f), new Vector3f(1f), new Vector3f(1f)
        );
    }

    public static final StreamCodec<FriendlyByteBuf, Mutation> STREAM_CODEC = StreamCodec.composite(
            StellarisCodecs.VECTOR3F_STREAMCODEC, Mutation::leftArmScale,
            StellarisCodecs.VECTOR3F_STREAMCODEC, Mutation::rightArmScale,
            StellarisCodecs.VECTOR3F_STREAMCODEC, Mutation::leftLegScale,
            StellarisCodecs.VECTOR3F_STREAMCODEC, Mutation::rightLegScale,
            StellarisCodecs.VECTOR3F_STREAMCODEC, Mutation::headScale,
            Mutation::new
    );

    public static final Codec<Mutation> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StellarisCodecs.VECTOR3F.fieldOf("left_arm_scale").forGetter(Mutation::leftArmScale),
            StellarisCodecs.VECTOR3F.fieldOf("right_arm_scale").forGetter(Mutation::rightArmScale),
            StellarisCodecs.VECTOR3F.fieldOf("left_leg_scale").forGetter(Mutation::leftLegScale),
            StellarisCodecs.VECTOR3F.fieldOf("right_leg_scale").forGetter(Mutation::rightLegScale),
            StellarisCodecs.VECTOR3F.fieldOf("head_scale").forGetter(Mutation::headScale)
    ).apply(instance, Mutation::new));


    public static Mutation randomMutation(Random rand) {
        return new Mutation(randomVec(rand), randomVec(rand), randomVec(rand), randomVec(rand), randomVec(rand));
    }


    public Mutation lerp(Mutation target, float t) {
        return new Mutation(
                leftArmScale.lerp(target.leftArmScale, t, new Vector3f()),
                rightArmScale.lerp(target.rightArmScale, t, new Vector3f()),
                leftLegScale.lerp(target.leftLegScale, t, new Vector3f()),
                rightLegScale.lerp(target.rightLegScale, t, new Vector3f()),
                headScale.lerp(target.headScale, t, new Vector3f())
        );
    }

    private static Vector3f randomVec(Random rand) {
        return new Vector3f(randomFactor(rand), randomFactor(rand), randomFactor(rand));
    }

    private static float randomFactor(Random rand) {
        return (float) Math.pow(MAX_FACTOR, rand.nextFloat() * 2f - 1f);
    }
}
