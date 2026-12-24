package org.exodusstudio.stellaris.common.radiation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;

import java.util.Random;


public record MutationState(Mutation start, Mutation target, float progress) {

    public static final Identifier ID = IdentifierUtils.id("mutation_state");

    public static final MutationState DEFAULT =
            new MutationState(Mutation.getDefaultMutation(), Mutation.randomMutation(new Random()), 0f);

    public static final Codec<MutationState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Mutation.CODEC.fieldOf("start_mutation").forGetter(MutationState::start),
            Mutation.CODEC.fieldOf("target_mutation").forGetter(MutationState::target),
            Codec.FLOAT.fieldOf("progress").forGetter(MutationState::progress)
    ).apply(instance, MutationState::new));

    public static final StreamCodec<FriendlyByteBuf, MutationState> STREAM_CODEC = StreamCodec.composite(
            Mutation.STREAM_CODEC, MutationState::start,
            Mutation.STREAM_CODEC, MutationState::target,
            ByteBufCodecs.FLOAT, MutationState::progress,
            MutationState::new
    );

    public MutationState {
        if (start == null) start = Mutation.getDefaultMutation();
        if (target == null) target = Mutation.randomMutation(new Random());
        progress = Mth.clamp(progress, 0f, 1f);
    }

    public Mutation current() {
        if (progress >= 1f) return target;
        if (progress <= 0f) return start;
        return start.lerp(target, progress);
    }

    public boolean isComplete() {
        return progress >= 1f;
    }

    public MutationState withProgress(float progress) {
        return new MutationState(start, target, progress);
    }

    public MutationState advance(float step) {
        return withProgress(progress + step);
    }


    public MutationState transitionTo(Mutation newTarget) {
        return new MutationState(current(), newTarget, 0f);
    }


    public MutationState transitionToDefault() {
        return transitionTo(Mutation.getDefaultMutation());
    }

    public MutationState randomizeTarget() {
        return new MutationState(current(), Mutation.randomMutation(new Random()), progress);
    }
}
