package org.exodusstudio.stellaris.fabric.common.registries;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import org.exodusstudio.stellaris.client.overlays.FadingHolder;
import org.exodusstudio.stellaris.common.assistant.AssistantPlayerData;
import org.exodusstudio.stellaris.common.infection.ParasitePlayerData;
import org.exodusstudio.stellaris.common.modules.Modules;
import org.exodusstudio.stellaris.common.modules.rocket.RocketModule;
import org.exodusstudio.stellaris.common.modules.rocket.RocketModules;
import org.exodusstudio.stellaris.common.modules.space_suit.SpaceSuitModule;
import org.exodusstudio.stellaris.common.modules.space_suit.SpaceSuitModules;
import org.exodusstudio.stellaris.common.radiation.MutationState;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.exodusstudio.stellaris.common.utils.MoonLoreUtils;
import org.exodusstudio.stellaris.common.utils.RadiationUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@SuppressWarnings("all")
public class DataAttachmentRegistry {

    public static HashMap<Identifier, AttachmentType<?>> ATTACHMENT_TYPES = new HashMap<>();

    public static final AttachmentType<Integer> OIL;
    public static final AttachmentType<? extends Modules<RocketModule>> ROCKET_MODULES;
    public static final AttachmentType<? extends Modules<SpaceSuitModule>> SPACE_SUIT_MODULES;
    public static final AttachmentType<FadingHolder> FADE;
    public static final AttachmentType<Integer> MOON_LORE_PROGRESSION;
    public static final AttachmentType<Boolean> PLAYER_IMMUNISED_TO_INFECTION;
    public static final AttachmentType<AssistantPlayerData> ASSISTANT_DATA;
    public static final AttachmentType<ParasitePlayerData> PARASITE_DATA;
    public static final AttachmentType<List<Pair<BlockPos, Float>>> RADIOACTIVE_BLOCKS_MAP;
    public static final AttachmentType<MutationState> MUTATION;

    public static void register() {

    }

    static {
        OIL = AttachmentRegistry.create(
                IdentifierUtils.id("oil"),
                builder -> builder
                        .initializer(() -> -1)
                        .persistent(Codec.INT) // persist across restarts
                        .syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all()) // only the player's own client needs the value for rendering
        );

        SPACE_SUIT_MODULES = AttachmentRegistry.create(
                IdentifierUtils.id("space_suit_modules"),
                builder -> builder
                        .initializer(SpaceSuitModules::empty) // start with a default value like hunger
                        .persistent(SpaceSuitModules.CODEC) // persist across restarts
                        .syncWith(SpaceSuitModules.STREAM_CODEC, AttachmentSyncPredicate.all()) // only the player's own client needs the value for rendering
        );

        ROCKET_MODULES = AttachmentRegistry.create(
                IdentifierUtils.id("rocket_modules"),
                builder -> builder
                        .initializer(RocketModules::empty) // start with a default value like hunger
                        .persistent(RocketModules.CODEC) // persist across restarts
                        .syncWith(RocketModules.STREAM_CODEC, AttachmentSyncPredicate.all()) // only the player's own client needs the value for rendering
        );

        MOON_LORE_PROGRESSION = AttachmentRegistry.create(
                MoonLoreUtils.MOON_LORE_PROGRESSION, builder -> builder.initializer(() -> -1).persistent(Codec.INT).syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all()).copyOnDeath()
        );

        PLAYER_IMMUNISED_TO_INFECTION = AttachmentRegistry.create(
                MoonLoreUtils.PLAYER_IMMUNISED_TO_INFECTION, builder -> builder.initializer(() -> false).persistent(Codec.BOOL).syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()).copyOnDeath()
        );


        ASSISTANT_DATA = AttachmentRegistry.create(
                AssistantPlayerData.KEY,
                builder -> builder
                        .initializer(AssistantPlayerData::empty)
                        .persistent(AssistantPlayerData.CODEC).copyOnDeath() // the client never reads this, so it is not synced
        );

        PARASITE_DATA = AttachmentRegistry.create(
                ParasitePlayerData.KEY,
                builder -> builder
                        .initializer(ParasitePlayerData::empty)
                        .persistent(ParasitePlayerData.CODEC).copyOnDeath() // server side history, the client never reads it
        );

        FADE = AttachmentRegistry.create(
                IdentifierUtils.id("player_fade"),
                builder -> builder
                        .initializer(() -> new FadingHolder(false, 0)) // start with a default value like hunger
                        .persistent(FadingHolder.CODEC) // persist across restarts
                        .syncWith(FadingHolder.STREAM_CODEC, AttachmentSyncPredicate.all()) // only the player's own client needs the value for rendering
        );

        RADIOACTIVE_BLOCKS_MAP = AttachmentRegistry.create(
                RadiationUtils.RADIATION_BLOCKS_MAP_ID,
                builder -> builder
                        .initializer(() -> new ArrayList<>()) // start with a default value like hunger
                        .persistent(RadiationUtils.RADIATION_BLOCK_MAP_CODEC) // persist across restarts
                        .syncWith(RadiationUtils.RADIATION_BLOCK_MAP_STREAMCODEC, AttachmentSyncPredicate.all()) // only the player's own client needs the value for rendering
        );

        MUTATION = AttachmentRegistry.create(
                MutationState.ID,
                builder -> builder
                        .initializer(() -> MutationState.DEFAULT) // start with a default value like hunger
                        .persistent(MutationState.CODEC) // persist across restarts
                        .syncWith(MutationState.STREAM_CODEC, AttachmentSyncPredicate.all())
                        .copyOnDeath() // only the player's own client needs the value for rendering
        );

        ATTACHMENT_TYPES.put(OIL.identifier(), OIL);
        ATTACHMENT_TYPES.put(ROCKET_MODULES.identifier(), ROCKET_MODULES);
        ATTACHMENT_TYPES.put(SPACE_SUIT_MODULES.identifier(), SPACE_SUIT_MODULES);
        ATTACHMENT_TYPES.put(FADE.identifier(), FADE);
        ATTACHMENT_TYPES.put(MOON_LORE_PROGRESSION.identifier(), MOON_LORE_PROGRESSION);
        ATTACHMENT_TYPES.put(PLAYER_IMMUNISED_TO_INFECTION.identifier(), PLAYER_IMMUNISED_TO_INFECTION);
        ATTACHMENT_TYPES.put(ASSISTANT_DATA.identifier(), ASSISTANT_DATA);
        ATTACHMENT_TYPES.put(PARASITE_DATA.identifier(), PARASITE_DATA);
        ATTACHMENT_TYPES.put(RADIOACTIVE_BLOCKS_MAP.identifier(), RADIOACTIVE_BLOCKS_MAP);
        ATTACHMENT_TYPES.put(MUTATION.identifier(), MUTATION);

    }


}
