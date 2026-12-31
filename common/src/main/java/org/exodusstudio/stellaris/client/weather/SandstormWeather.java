package org.exodusstudio.stellaris.client.weather;

import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.exodusstudio.stellaris.common.registries.SoundRegistry;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.exodusstudio.stellaris.common.world.attribute.EnvironmentAttributesRegistry;
import org.jetbrains.annotations.Nullable;

public class SandstormWeather implements CustomWeather {

    private final static Identifier SANDSTORM_LOCATION = IdentifierUtils.texture("environment/sandstorm");


    @Override
    public boolean isActive(Level level, BlockPos pos) {
        return level.environmentAttributes().getValue(EnvironmentAttributesRegistry.SANDSTORM.get(), pos);
    }

    @Override
    public @Nullable SoundEvent getSoundEvent() {
        return SoundRegistry.WIND.get();
    }


    @Override
    public @Nullable ParticleOptions getGroundParticle() {
        return null;
    }

    @Override
    public Identifier getTexture() {
        return SANDSTORM_LOCATION;
    }

    @Override
    public ColumnType getColumnType() {
        return ColumnType.CUSTOM;
    }


    @Override
    public WeatherEffectRenderer.ColumnInstance createColumnInstance(final RandomSource random, final int ticks, final int x, final int bottomY, final int topY, final int z, final int lightCoords, final float partialTicks) {
        float time = (float) ticks + partialTicks;
        float u = (float) (random.nextDouble() + (double) (time * 0.07F * (float) random.nextGaussian()));
        float v = (float) (random.nextDouble() + (double) (time * (float) random.nextGaussian() * 0.007F));
        float vOffset = -((float) (ticks & 511) + partialTicks) / 512f;
        int brightenedLightCoords = LightCoordsUtil.pack((LightCoordsUtil.block(lightCoords) * 3 + 15) / 4, (LightCoordsUtil.sky(lightCoords) * 3 + 15) / 4);
        return new WeatherEffectRenderer.ColumnInstance(x, z, bottomY, topY, u, vOffset + v, brightenedLightCoords);
    }

}
