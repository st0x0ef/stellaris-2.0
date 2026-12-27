package org.exodusstudio.stellaris.client.weather;

import net.minecraft.client.renderer.WeatherEffectRenderer;

import java.util.List;

public interface CustomWeatherGetter {

    public List<WeatherEffectRenderer.ColumnInstance> stellaris$customWeatherColumns();

    CustomWeather stellaris$getCurrentCustomWeather();

    void stellaris$setCurrentCustomWeather(CustomWeather weather);

}
