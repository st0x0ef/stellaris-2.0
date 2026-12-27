package org.exodusstudio.stellaris.client.weather;

import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public interface CustomWeather {

    boolean isActive(Level level, BlockPos pos);

    @Nullable
    SoundEvent getSoundEvent();

    @Nullable
    ParticleOptions getGroundParticle();

    Identifier getTexture();

    default ColumnType getColumnType() {
        return ColumnType.RAIN;
    }

    @Nullable
    default ParticleOptions getDrippingParticle() {
        return null;
    }

    default WeatherEffectRenderer.ColumnInstance createColumnInstance(final RandomSource random, final int ticks, final int x, final int bottomY, final int topY, final int z, final int lightCoords, final float partialTicks) {
        return null;
    }

    enum ColumnType {
        CUSTOM,
        RAIN,
        SNOW
    }

}
