package org.exodusstudio.stellaris.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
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
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.client.weather.SandstormWeatherGetter;
import org.exodusstudio.stellaris.common.registries.SoundRegistry;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.exodusstudio.stellaris.common.world.attribute.EnvironmentAttributesRegistry;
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
    protected abstract void renderInstances(final VertexConsumer builder, final List<WeatherEffectRenderer.ColumnInstance> columns, final Vec3 cameraPos, final float maxAlpha, final int radius, final float intensity);

    @Shadow
    protected abstract void renderWeather(final RenderPass renderPass, final AbstractTexture texture, final int startColumn, final int columnCount);

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;getLightCoords(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;)I"), cancellable = true)
    public void stellaris$setSandstorm(Level level, int ticks, float partialTicks, Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci,
                                       @Local(name = "x") int x, @Local(name = "y0") int y0, @Local(name = "y1") int y1, @Local(name = "z") int z, @Local(name = "mutablePos") BlockPos.MutableBlockPos mutablePos, @Local(name = "lightSampleY") int lightSampleY, @Local(name = "random") RandomSource random, @Local(name = "precipitation") Biome.Precipitation precipitation) {

        int lightCoords = LevelRenderer.getLightCoords(level, mutablePos.set(x, lightSampleY, z));

        Boolean sandstormEntry = level.environmentAttributes().getValue(EnvironmentAttributesRegistry.SANDSTORM.get(), mutablePos);

        //Inverse logic for test
        if (!sandstormEntry) {

            SandstormWeatherGetter sandstormGetter = (SandstormWeatherGetter) renderState;

            sandstormGetter.stellaris$getSandstorms().add(this.createSandstormColumnInstance(random, ticks, x, y0, y1, z, lightCoords, partialTicks));

        }
    }

    @ModifyVariable(
            method = "extractRenderState",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;getLightCoords(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;)I",
                    shift = At.Shift.AFTER
            ),
            name = "precipitation")
    private Biome.Precipitation stellaris$modifyPrecipitation(Biome.Precipitation precipitation, @Local(argsOnly = true) Level level, @Local(name = "mutablePos") BlockPos.MutableBlockPos mutablePos
    ) {
        boolean sandstorm = level.environmentAttributes().getValue(EnvironmentAttributesRegistry.SANDSTORM.get(), mutablePos);


        //TODO : remvoe this, test only
        //return sandstorm ? Biome.Precipitation.NONE : precipitation;
        return Biome.Precipitation.NONE;
    }

    @WrapOperation(
            method = "render",
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0)
    )
    private int stellaris$addSandStormSize(@NonNull List instance, Operation<Integer> original, @Local WeatherRenderState renderState) {
        SandstormWeatherGetter sandstormGetter = (SandstormWeatherGetter) renderState;

        return original.call(instance) + sandstormGetter.stellaris$getSandstorms().size();
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;renderInstances(Lcom/mojang/blaze3d/vertex/VertexConsumer;Ljava/util/List;Lnet/minecraft/world/phys/Vec3;FIF)V", ordinal = 1), cancellable = true)
    public void stellaris$buildSandstorm(Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci, @Local BufferBuilder bufferBuilder) {
        SandstormWeatherGetter sandstormGetter = (SandstormWeatherGetter) renderState;

        renderInstances(bufferBuilder, sandstormGetter.stellaris$getSandstorms(), cameraPos, 1.0f, renderState.radius, renderState.intensity);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getTextureManager()Lnet/minecraft/client/renderer/texture/TextureManager;"))
    public void stellaris$getSandstormTexture(Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci) {

        TextureManager textureManager = Minecraft.getInstance().getTextureManager();

        if (stellaris$sandstormTexture == null) {
            stellaris$sandstormTexture = textureManager.getTexture(SANDSTORM_LOCATION);
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;renderWeather(Lcom/mojang/blaze3d/systems/RenderPass;Lnet/minecraft/client/renderer/texture/AbstractTexture;II)V", ordinal = 1), cancellable = true)
    public void stellaris$renderSandstorm(Vec3 cameraPos, WeatherRenderState renderState, CallbackInfo ci, @Local RenderPass renderPass) {

        if (stellaris$sandstormTexture == null) {
            return;
        }

        SandstormWeatherGetter sandstormGetter = (SandstormWeatherGetter) renderState;

        renderWeather(renderPass, stellaris$sandstormTexture, renderState.rainColumns.size() + renderState.snowColumns.size(), sandstormGetter.stellaris$getSandstorms().size());
    }

    @Inject(method = "tickRainParticles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"), cancellable = true)
    public void stellaris$deleteRainParticles(ClientLevel level, Camera camera, int ticks, ParticleStatus particleStatus, int weatherRadius, CallbackInfo ci, @Local(name = "rainParticlePosition") BlockPos rainParticlePosition) {
        boolean sandstorm = level.environmentAttributes().getValue(EnvironmentAttributesRegistry.SANDSTORM.get(), rainParticlePosition);

        if(!sandstorm) {
            ci.cancel();
        }

    }

    //Will be used to replace rain particles for custom weather
    @WrapOperation(
            method = "tickRainParticles",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private void stellaris$removeRainParticles (ClientLevel instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd, Operation<Void> original, @Local(name = "rainParticlePosition") BlockPos rainParticlePosition) {

        boolean sandstorm = instance.environmentAttributes().getValue(EnvironmentAttributesRegistry.SANDSTORM.get(), rainParticlePosition);

        //TODO remove this, test only
        sandstorm = true;

        if(!sandstorm) {
            original.call(instance, particle, x, y, z, xd, yd, zd);
        }
    }


    //TODO fix sound
    @WrapOperation(
            method = "tickRainParticles",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;playLocalSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V")
    )
    private void stellaris$replaceRainSound (ClientLevel instance, BlockPos blockPos, SoundEvent soundEvent, SoundSource soundSource, float v, float v1, boolean b, Operation<Void> original, @Local(name = "rainParticlePosition") BlockPos rainParticlePosition) {

        boolean sandstorm = instance.environmentAttributes().getValue(EnvironmentAttributesRegistry.SANDSTORM.get(), rainParticlePosition);

        //TODO remove this, test only
        sandstorm = true;

        if(sandstorm) {
            // Replace the rain sound with the wind sound
            instance.playLocalSound(blockPos, SoundRegistry.WIND.get(), soundSource, v, v1, b);

        } else {
            original.call(instance, blockPos, soundEvent, soundSource, v, v1, b);

        }
    }



    @Unique
    private WeatherEffectRenderer.ColumnInstance createSandstormColumnInstance(final RandomSource random, final int ticks, final int x, final int bottomY, final int topY, final int z, final int lightCoords, final float partialTicks) {
        float time = (float) ticks + partialTicks;
        float u = (float) (random.nextDouble() + (double) (time * 0.07F * (float) random.nextGaussian()));
        float v = (float) (random.nextDouble() + (double) (time * (float) random.nextGaussian() * 0.007F));
        float vOffset = -((float) (ticks & 511) + partialTicks) / 512f;
        int brightenedLightCoords = LightCoordsUtil.pack((LightCoordsUtil.block(lightCoords) * 3 + 15) / 4, (LightCoordsUtil.sky(lightCoords) * 3 + 15) / 4);
        return new WeatherEffectRenderer.ColumnInstance(x, z, bottomY, topY, u, vOffset + v, brightenedLightCoords);
    }


    @Mixin(WeatherRenderState.class)
    public static class WeatherRenderStateMixin implements SandstormWeatherGetter {

        @Final
        @Unique
        public final List<WeatherEffectRenderer.ColumnInstance> stellaris$sandstormsColumns = new ArrayList<>();


        @Override
        public List<WeatherEffectRenderer.ColumnInstance> stellaris$getSandstorms() {
            return stellaris$sandstormsColumns;
        }

        @Inject(method = "reset", at = @At("TAIL"), cancellable = false)
        public void stellaris$resetCustomWeather(CallbackInfo ci) {
            this.stellaris$sandstormsColumns.clear();
        }
    }

}
