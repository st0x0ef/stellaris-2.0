package org.exodusstudio.stellaris.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.exodusstudio.stellaris.client.weather.CustomWeather;
import org.exodusstudio.stellaris.client.weather.CustomWeatherRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LeavesBlock.class)
public class LeavesBlockMixin {

    @WrapOperation(
        method = "animateTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/LeavesBlock;makeDrippingWaterParticles(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V"
        )
    )
    private void stellaris$removeDrippingWater(Level level, BlockPos pos, RandomSource random, BlockState belowState, BlockPos below, Operation<Void> original) {
        CustomWeather currentWeather = CustomWeatherRegistry.getCurrentWeather(level, pos);
        if (currentWeather != null) {
            if(currentWeather.getDrippingParticle() != null) {
                stellaris$makeDrippingParticles(level, pos, random, belowState, below, currentWeather.getDrippingParticle());
            }
        } else {
            original.call(level, pos, random, belowState, below);
        }
    }

    @Unique
    private void stellaris$makeDrippingParticles(final Level level, final BlockPos pos, final RandomSource random, final BlockState belowState, final BlockPos below, ParticleOptions particleType) {
        if (level.isRainingAt(pos.above())) {
            if (random.nextInt(15) == 1) {
                if (!belowState.canOcclude() || !belowState.isFaceSturdy(level, below, Direction.UP)) {
                    ParticleUtils.spawnParticleBelow(level, pos, random, particleType);
                }
            }
        }
    }

}
