package org.exodusstudio.stellaris.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import org.exodusstudio.stellaris.client.weather.CustomWeather;
import org.exodusstudio.stellaris.client.weather.CustomWeatherGetter;
import org.exodusstudio.stellaris.client.weather.CustomWeatherRegistry;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(WeatherEffectRenderer.class)
public abstract class CustomWeatherMixin {

    @Final
    @Unique
    private final static Identifier SANDSTORM_LOCATION = IdentifierUtils.texture("environment/sandstorm");

    @Unique
    private AbstractTexture stellaris$sandstormTexture;

    @Shadow
    protected abstract WeatherEffectRenderer.ColumnInstance createSnowColumnInstance(RandomSource random, int ticks, int x,
                                                                                     int bottomY, int topY, int z, int lightCoords, float partialTicks);

    @Shadow
    protected abstract WeatherEffectRenderer.ColumnInstance createRainColumnInstance(RandomSource random, int ticks, int x,
                                                                                     int bottomY, int topY, int z, int lightCoords, float partialTicks);


    @Shadow
    protected abstract void renderInstances(final VertexConsumer builder, final List<WeatherEffectRenderer.ColumnInstance> columns, final Vec3 cameraPos, final float maxAlpha, final int radius, final float intensity);

    @Shadow
    protected abstract void renderWeather(final RenderPass renderPass, final AbstractTexture texture, final int startColumn, final int columnCount);

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;getLightCoords(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;)I"), cancellable = true)
    public void stellaris$setSandstorm(Level level, int ticks, float partialTicks, Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci,
                                       @Local(name = "x") int x, @Local(name = "y0") int y0, @Local(name = "y1") int y1, @Local(name = "z") int z, @Local(name = "mutablePos") BlockPos.MutableBlockPos mutablePos, @Local(name = "lightSampleY") int lightSampleY, @Local(name = "random") RandomSource random, @Local(name = "precipitation") Biome.Precipitation precipitation) {

        int lightCoords = LevelRenderer.getLightCoords(level, mutablePos.set(x, lightSampleY, z));


        CustomWeather currentWeather = CustomWeatherRegistry.getCurrentWeather(level, mutablePos);

        if(currentWeather != null) {
            CustomWeatherGetter sandstormGetter = (CustomWeatherGetter) renderState;

            sandstormGetter.stellaris$setCurrentCustomWeather(currentWeather);

            switch (currentWeather.getColumnType()) {
                case CUSTOM -> sandstormGetter.stellaris$customWeatherColumns().add(currentWeather.createColumnInstance(random, ticks, x, y0, y1, z, lightCoords, partialTicks));
                case RAIN -> sandstormGetter.stellaris$customWeatherColumns().add(createRainColumnInstance(random, ticks, x, y0, y1, z, lightCoords, partialTicks));
                case SNOW -> sandstormGetter.stellaris$customWeatherColumns().add(createSnowColumnInstance(random, ticks, x, y0, y1, z, lightCoords, partialTicks));
            }
        }

    }

    @ModifyVariable(
            method = "extractRenderState",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;getLightCoords(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;)I",
                    shift = At.Shift.AFTER
            ),
            name = "precipitation")
    private Biome.Precipitation stellaris$modifyPrecipitation(Biome.Precipitation precipitation, @Local(name = "renderState") WeatherRenderState renderState, @Local(argsOnly = true) Level level, @Local(name = "mutablePos") BlockPos.MutableBlockPos mutablePos
    ) {

        CustomWeatherGetter customWeatherGetter = (CustomWeatherGetter) renderState;

        boolean isCustomWeatherActive = customWeatherGetter.stellaris$getCurrentCustomWeather() != null;
        return isCustomWeatherActive ? Biome.Precipitation.NONE : precipitation;
    }

    @WrapOperation(
            method = "render",
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0)
    )
    private int stellaris$addSandStormSize(@NonNull List instance, Operation<Integer> original, @Local WeatherRenderState renderState) {
        CustomWeatherGetter sandstormGetter = (CustomWeatherGetter) renderState;

        return original.call(instance) + sandstormGetter.stellaris$customWeatherColumns().size();
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;renderInstances(Lcom/mojang/blaze3d/vertex/VertexConsumer;Ljava/util/List;Lnet/minecraft/world/phys/Vec3;FIF)V", ordinal = 1), cancellable = true)
    public void stellaris$buildSandstorm(Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci, @Local BufferBuilder bufferBuilder) {
        CustomWeatherGetter sandstormGetter = (CustomWeatherGetter) renderState;

        renderInstances(bufferBuilder, sandstormGetter.stellaris$customWeatherColumns(), cameraPos, 1.0f, renderState.radius, renderState.intensity);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getTextureManager()Lnet/minecraft/client/renderer/texture/TextureManager;"))
    public void stellaris$getSandstormTexture(Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci) {

        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        CustomWeatherGetter sandstormGetter = (CustomWeatherGetter) renderState;


        if (stellaris$sandstormTexture == null && sandstormGetter.stellaris$getCurrentCustomWeather() != null) {
            stellaris$sandstormTexture = textureManager.getTexture(sandstormGetter.stellaris$getCurrentCustomWeather().getTexture());
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;renderWeather(Lcom/mojang/blaze3d/systems/RenderPass;Lnet/minecraft/client/renderer/texture/AbstractTexture;II)V", ordinal = 1), cancellable = true)
    public void stellaris$renderSandstorm(Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci, @Local RenderPass renderPass) {

        if (stellaris$sandstormTexture == null) {
            return;
        }

        CustomWeatherGetter sandstormGetter = (CustomWeatherGetter) renderState;

        renderWeather(renderPass, stellaris$sandstormTexture, renderState.rainColumns.size() + renderState.snowColumns.size(), sandstormGetter.stellaris$customWeatherColumns().size());
    }

    //Will be used to replace rain particles for custom weather
    @WrapOperation(
            method = "tickRainParticles",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private void stellaris$removeRainParticles (ClientLevel instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd, Operation<Void> original, @Local(name = "rainParticlePosition") BlockPos rainParticlePosition) {

        CustomWeather currentWeather = CustomWeatherRegistry.getCurrentWeather(instance, rainParticlePosition);

        if(currentWeather != null  ) {
            if(currentWeather.getGroundParticle() != null) {
                original.call(instance, currentWeather.getGroundParticle(), x, y, z, xd, yd, zd);
            }
        } else {
            original.call(instance, particle, x, y, z, xd, yd, zd);
        }

    }


    @WrapOperation(
            method = "tickRainParticles",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;playLocalSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V")
    )
    private void stellaris$replaceRainSound (ClientLevel instance, BlockPos blockPos, SoundEvent soundEvent, SoundSource soundSource, float v, float v1, boolean b, Operation<Void> original, @Local(name = "rainParticlePosition") BlockPos rainParticlePosition) {

        CustomWeather currentWeather = CustomWeatherRegistry.getCurrentWeather(instance, rainParticlePosition);

        if(currentWeather != null ) {

            if(currentWeather.getSoundEvent() != null) {
                instance.playLocalSound(blockPos, currentWeather.getSoundEvent(), soundSource, v, v1, b);
            }
        } else {
            original.call(instance, blockPos, soundEvent, soundSource, v, v1, b);

        }
    }



    @Mixin(WeatherRenderState.class)
    public static class WeatherRenderStateMixin implements CustomWeatherGetter {

        @Final
        @Unique
        public final List<WeatherEffectRenderer.ColumnInstance> stellaris$sandstormsColumns = new ArrayList<>();

        @Unique
        public  CustomWeather stellaris$currentCustomWeather = null;


        @Override
        public List<WeatherEffectRenderer.ColumnInstance> stellaris$customWeatherColumns() {
            return stellaris$sandstormsColumns;
        }

        @Override
        public CustomWeather stellaris$getCurrentCustomWeather() {
            return stellaris$currentCustomWeather;
        }

        @Override
        public void stellaris$setCurrentCustomWeather(CustomWeather weather) {
            stellaris$currentCustomWeather = weather;
        }

        @Inject(method = "reset", at = @At("TAIL"), cancellable = false)
        public void stellaris$resetCustomWeather(CallbackInfo ci) {
            this.stellaris$sandstormsColumns.clear();
            stellaris$currentCustomWeather = null;
        }
    }

}
