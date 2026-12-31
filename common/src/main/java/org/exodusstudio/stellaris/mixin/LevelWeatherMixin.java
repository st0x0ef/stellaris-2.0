package org.exodusstudio.stellaris.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.data.Planet;
import org.exodusstudio.stellaris.common.data.PlanetsData;
import org.exodusstudio.stellaris.common.world.attribute.EnvironmentAttributesRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class LevelWeatherMixin {
    @Inject(method = "canHaveWeather", at = @At("HEAD"), cancellable = true)
    private void cancelWeatherWithoutAtmosphere(CallbackInfoReturnable<Boolean> cir) {

        Level level = (Level) (Object) this;

        if(level.environmentAttributes() == null) {
            return;
        }

        boolean noWeatherAttribute = level.environmentAttributes().getDimensionValue(EnvironmentAttributesRegistry.WEATHER.get());

        if (noWeatherAttribute) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "precipitationAt", at = @At("HEAD"), cancellable = true)
    private void stellaris$noPrecipitation(BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        Level level = (Level) (Object) this;

        if(level.environmentAttributes() == null) {
            return;
        }

        boolean hasWeather = level.environmentAttributes().getValue(EnvironmentAttributesRegistry.WEATHER.get(), pos);

        if(!hasWeather) {
            cir.setReturnValue(Biome.Precipitation.NONE);
        }

    }
}
