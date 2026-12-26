package org.exodusstudio.stellaris.client.weather;

import net.minecraft.client.renderer.WeatherEffectRenderer;

import java.util.List;

public interface SandstormWeatherGetter {

    public List<WeatherEffectRenderer.ColumnInstance> stellaris$getSandstorms();

}
