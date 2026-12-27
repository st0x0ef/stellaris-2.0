package org.exodusstudio.stellaris.client.weather;

import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Interface for custom weather types.
 */
public interface CustomWeather {

    /**
     * Determines if the custom weather is active at the given position in the level.
     * @param level the current level
     * @param pos the position to check for weather activity
     * @return true if the weather is active, false otherwise
     */
    boolean isActive(Level level, BlockPos pos);

    /**
     * Gets the sound that will be played during this weather. Returns null if no sound should be played.
     * @return the sound event for this weather, or null if no sound should be played
     */
    @Nullable
    SoundEvent getSoundEvent();

    /**
     * Gets the particle that will be generated on the ground during this weather.
     * @return the particle options for the ground particle, or null if no particle should be generated
     */
    @Nullable
    ParticleOptions getGroundParticle();

    /**
     * Gets the texture that will be used for this weather's visual effects.
     * @return the texture identifier
     */
    Identifier getTexture();

    /**
     * The type of column that will be used for this weather's visual effects.
     * This can be either CUSTOM, RAIN, or SNOW.
     * RAIN : will use the default rain column type
     * SNOW : will use the default snow column type
     * CUSTOM : will use a custom column type defined by the createColumnInstance method implementation
     * @return the column type for this weather
     */
    default ColumnType getColumnType() {
        return ColumnType.RAIN;
    }

    /**
     * Gets the particle that will drip from leaves/ceiling.
     * @return the particle used for dripping, or null if no particle should be used
     */
    @Nullable
    default ParticleOptions getDrippingParticle() {
        return null;
    }

    /**
     * Creates a column instance for this weather's visual effects.
     * Called only if getColumnType() returns CUSTOM.
     * @return the column instance for this weather
     */
    default WeatherEffectRenderer.ColumnInstance createColumnInstance(final RandomSource random, final int ticks, final int x, final int bottomY, final int topY, final int z, final int lightCoords, final float partialTicks) {
        return null;
    }

    enum ColumnType {
        CUSTOM,
        RAIN,
        SNOW
    }

}
