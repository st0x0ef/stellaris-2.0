package org.exodusstudio.stellaris.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.utils.RadiationUtils;
import org.exodusstudio.stellaris.platform.DataAttachmentsPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Random;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {

    @Inject(
            method = "tickChunk",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V",
                    shift = At.Shift.AFTER
            )
    )
    public void stellaris$tickChunk(LevelChunk chunk, int tickSpeed, CallbackInfo ci) {
        List<Pair<BlockPos, Float>> radiationBlocks = DataAttachmentsPlatform.getChunkData(chunk, RadiationUtils.RADIATION_BLOCKS_MAP_ID, List.class);
        ServerLevel level = (ServerLevel)(Object)this;

        if(radiationBlocks != null && !radiationBlocks.isEmpty()) {
            Random random = new Random();
            for(Pair<BlockPos, Float> blockPair : radiationBlocks) {

                if(blockPair.getSecond() <= Stellaris.CONFIG.radiationConfig.radiationLevelThreshold) {
                    continue;
                }

                if(random.nextInt(100) < Stellaris.CONFIG.radiationConfig.radiationPropagationChance) {
                    RadiationUtils.propagateRadiation(level, blockPair.getFirst(), blockPair.getSecond());
                }
            }

        }
    }

}
