package org.exodusstudio.stellaris.client.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.exodusstudio.stellaris.common.world.attribute.EnvironmentAttributesRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public class CustomWeatherRegistry {

    private static final HashMap<Identifier, CustomWeather> weatherMap = new HashMap<>();

    public static Identifier SANDSTORM = registerWeather(IdentifierUtils.id("sandstorm"), new SandstormWeather());

    public static void init() {

    }

    public static Identifier registerWeather(Identifier id, CustomWeather weather) {
        weatherMap.put(id, weather);
        return id;
    }

    @Nullable
    public static CustomWeather getWeather(Identifier id) {
        return weatherMap.get(id);
    }

    @Nullable
    public static CustomWeather getCurrentWeather(Level level, BlockPos pos) {
        boolean isWeatherDisabled = !level.environmentAttributes().getValue(EnvironmentAttributesRegistry.WEATHER.get(), pos);

        if(isWeatherDisabled) {
            return null;
        }

        for (CustomWeather weather : weatherMap.values()) {
            if (weather.isActive(level, pos)) {
                return weather;
            }
        }
        return null;
    }
}
