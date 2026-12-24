package org.exodusstudio.stellaris.common.utils;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.Vec3;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.radiation.MutationState;
import org.exodusstudio.stellaris.common.registries.DamageTypesRegistry;
import org.exodusstudio.stellaris.common.registries.EffectsRegistry;
import org.exodusstudio.stellaris.common.registries.TagsRegistry;
import org.exodusstudio.stellaris.platform.DataAttachmentsPlatform;

import java.util.*;

public class RadiationUtils {

    public static final StreamCodec<ByteBuf, List<Pair<BlockPos, Float>>> RADIATION_BLOCK_MAP_STREAMCODEC = Utils.pairStreamCodec(BlockPos.STREAM_CODEC, ByteBufCodecs.FLOAT).apply(ByteBufCodecs.list());
    public static Identifier RADIATION_BLOCKS_MAP_ID = IdentifierUtils.id("radioactive_blocks_map");
    public static Codec<List<Pair<BlockPos, Float>>> RADIATION_BLOCK_MAP_CODEC = Codec.pair(BlockPos.CODEC.fieldOf("blockPos").codec(), Codec.FLOAT.fieldOf("radiationLevel").codec()).listOf().fieldOf("radiationBlock").codec();

    @SuppressWarnings("unchecked")
    public static void modifyBlockMap(ChunkAccess chunk, BlockPos pos, float radiationLevel, boolean remove) {

        List<Pair<BlockPos, Float>> blockList = DataAttachmentsPlatform.getChunkData(chunk, RADIATION_BLOCKS_MAP_ID, List.class);

        if (blockList == null) blockList = new ArrayList<>();

        HashMap<BlockPos, Float> blockMap = pairListToMap(blockList);

        if (remove) {
            blockMap.remove(pos);
        } else {
            if (blockMap.containsKey(pos)) {
                Stellaris.LOG.error("Saving an already existing radioactive block at {}. Overriding it", pos);
            }
            blockMap.put(pos, radiationLevel);
        }


        DataAttachmentsPlatform.saveChunkData(chunk, RADIATION_BLOCKS_MAP_ID, mapToPairList(blockMap));
    }

    public static List<Pair<BlockPos, Float>> getRadioactiveBlocksInRadius(ServerLevel level, BlockPos center, int radius) {
        List<Pair<BlockPos, Float>> blocksInRadius = new ArrayList<>();

        int minChunkX = (center.getX() - radius) >> 4;
        int maxChunkX = (center.getX() + radius) >> 4;
        int minChunkZ = (center.getZ() - radius) >> 4;
        int maxChunkZ = (center.getZ() + radius) >> 4;

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                ChunkAccess chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) continue;

                for (Pair<BlockPos, Float> pair : getRadioactiveBlocks(chunk)) {
                    if (pair.getFirst().closerThan(center, radius)) {
                        blocksInRadius.add(pair);
                    }
                }
            }
        }

        return blocksInRadius;
    }

    public static float getBlockRadiation(Level level, BlockPos blockPos) {
        Map<BlockPos, Float> radioactiveBlocks = pairListToMap(getRadioactiveBlocks(level.getChunk(blockPos)));

        return radioactiveBlocks.getOrDefault(blockPos, 0f);
    }


    public static List<Pair<BlockPos, Float>> getRadioactiveBlocks(ChunkAccess chunk) {
        List<Pair<BlockPos, Float>> blockList = DataAttachmentsPlatform.getChunkData(chunk, RADIATION_BLOCKS_MAP_ID, List.class);

        if (blockList == null) blockList = new ArrayList<>();

        return blockList;
    }

    public static HashMap<BlockPos, Float> pairListToMap(List<Pair<BlockPos, Float>> blockList) {
        return blockList.stream().collect(HashMap::new, (m, p) -> m.put(p.getFirst(), p.getSecond()), HashMap::putAll);
    }

    public static List<Pair<BlockPos, Float>> mapToPairList(Map<BlockPos, Float> map) {
        return map.entrySet().stream().map((e) -> Pair.of(e.getKey(), e.getValue())).toList();
    }

    public static void hurtEntity(LivingEntity entity, float radiationLevel) {
        if (entity.level().isClientSide()) return;
        ServerLevel serverLevel = (ServerLevel) entity.level();

        if (radiationLevel > 0f) {
            entity.hurtServer(serverLevel,
                    DamageTypesRegistry.source(serverLevel, DamageTypesRegistry.RADIATION),
                    radiationLevel * Stellaris.CONFIG.radiationConfig.radiationDamageMultiplier);

            if (Stellaris.CONFIG.radiationConfig.mutationEffectChance > 0) {
                int chance = Stellaris.CONFIG.radiationConfig.mutationEffectChance;
                if (serverLevel.getRandom().nextInt(chance) == 0) {

                    Holder<MobEffect> mutation = EffectsRegistry.getHolder(EffectsRegistry.MUTATION);

                    entity.addEffect(new MobEffectInstance(mutation, 100, 0));
                }
            }

        }
    }

    public static MutationState getMutationStateForEntity(Entity entity) {
        if (!entity.stellaris$hasDataAttachments(MutationState.ID)) {
            entity.stellaris$saveDataAttachments(MutationState.ID, MutationState.DEFAULT);
        }
        return entity.stellaris$getDataAttachments(MutationState.ID, MutationState.class);
    }

    public static void propagateRadiation(ServerLevel level, BlockPos pos, float radiationLevel) {
        if (level.isClientSide()) return;

        List<BlockPos> adjacentBlocks = List.of(
                pos.above(),
                pos.below(),
                pos.north(),
                pos.south(),
                pos.east(),
                pos.west()
        );

        for (BlockPos adjacentPos : adjacentBlocks) {
            float existingRadiation = getBlockRadiation(level, adjacentPos);
            BlockState adjacentBlockState = level.getBlockState(adjacentPos);

            //We don't want to propagate radiation to already radioactive blocks, as it would make them even more radioactive and cause a chain reaction
            if (existingRadiation > 0f || adjacentBlockState.isAir() || adjacentBlockState.is(TagsRegistry.BlockTags.RADIATION_PROOF)) {
                continue;
            }

            float newRadiation = radiationLevel * Stellaris.CONFIG.radiationConfig.radiationPropagationMultiplier;

            modifyBlockMap(level.getChunk(adjacentPos), adjacentPos, newRadiation, false);
            spawnRadiationParticles(level, adjacentPos);

        }
    }


    private static void spawnRadiationParticles(final ServerLevel level, final BlockPos pos) {
        RandomSource random = level.getRandom();


        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos.getCenter()) < (double) 4096.0F) {

                for (Direction direction : Direction.values()) {

                    Direction.Axis axis = direction.getAxis();
                    double dx = axis == Direction.Axis.X ? (double) 0.5F + (double) 0.5625F * (double) direction.getStepX() : (double) random.nextFloat();
                    double dy = axis == Direction.Axis.Y ? (double) 0.5F + (double) 0.5625F * (double) direction.getStepY() : (double) random.nextFloat();
                    double dz = axis == Direction.Axis.Z ? (double) 0.5F + (double) 0.5625F * (double) direction.getStepZ() : (double) random.nextFloat();

                    int count = random.nextInt(5) + 1;
                    player.connection.send(new ClientboundLevelParticlesPacket(new DustParticleOptions(Utils.getMinecraftColor("green"), 1.0F), false,  false, (double) pos.getX() + dx, (double) pos.getY() + dy, (double) pos.getZ() + dz,0.0F, 0.0F, 0.0F, 1, count));

                }
            }
        }


    }

}

