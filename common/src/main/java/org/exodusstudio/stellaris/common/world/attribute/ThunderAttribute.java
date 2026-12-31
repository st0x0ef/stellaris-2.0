package org.exodusstudio.stellaris.common.world.attribute;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.exodusstudio.stellaris.Stellaris;


public record ThunderAttribute(boolean alwaysActive, float percentageEachTick, boolean visualOnly) {

    public static final ThunderAttribute DEFAULT = new ThunderAttribute(false, 0f, true);

    public static final Codec<ThunderAttribute> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("always_active").forGetter(ThunderAttribute::alwaysActive),
            Codec.FLOAT.fieldOf("percentage_each_tick").forGetter(ThunderAttribute::percentageEachTick),
            Codec.BOOL.fieldOf("visual_only").forGetter(ThunderAttribute::visualOnly)
    ).apply(instance, ThunderAttribute::new));

    public void tickChunk(ServerLevel level, LevelChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();

        boolean isThunderActive = alwaysActive || level.isThundering();

        if(!isThunderActive) {
            return;
        }
        if (level.getRandom().nextFloat() < percentageEachTick / 100f) {
            BlockPos pos = level.findLightningTargetAround(level.getBlockRandomPos(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ(), 15));
            LightningBolt bolt =  EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
            if (bolt != null) {
                bolt.snapTo(Vec3.atBottomCenterOf(pos));
                bolt.setVisualOnly(visualOnly);
                level.addFreshEntity(bolt);
            }
        }
    }
}
