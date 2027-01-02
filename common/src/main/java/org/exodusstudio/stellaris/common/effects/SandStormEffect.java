package org.exodusstudio.stellaris.common.effects;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.MobEffectFogEnvironment;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.exodusstudio.stellaris.common.registries.EffectsRegistry;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.joml.Vector4f;

public class SandStormEffect extends MobEffect {

    public static int BLEND_DURATION = 40;

    public static Identifier SANDSTORM_OVERLAY = IdentifierUtils.id("overlay/sandstorm_overlay");

    public SandStormEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFA500);
    }

    @Override
    public int getBlendInDurationTicks() {
        return BLEND_DURATION;
    }

    @Override
    public int getBlendOutDurationTicks() {
        return BLEND_DURATION;
    }

    public int getBlendOutAdvanceTicks() {
        return BLEND_DURATION;
    }

    public static boolean canApplyEffect(MobEffectInstance effect) {
        int padding = 10;
        MobEffect effectType = effect.getEffect().value();
        return effect.getDuration() <= BLEND_DURATION + padding || effect.getDuration() >= effectType.getBlendOutAdvanceTicks() - padding;
    }

    @Environment(EnvType.CLIENT)
    public static class SandStormFogFunction extends MobEffectFogEnvironment  {


        @Override
        public Holder<MobEffect> getMobEffect() {
            return EffectsRegistry.getHolder(EffectsRegistry.SANDSTORM);
        }

        @Override
        public boolean providesColor() {
            return true;
        }

        @Override
        public void setupFog(FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker deltaTracker) {
            Entity var7 = camera.entity();
            if (var7 instanceof LivingEntity livingEntity) {
                MobEffectInstance effect = livingEntity.getEffect(this.getMobEffect());
                if (effect != null) {
                    float distance = effect.isInfiniteDuration() ? 20.0F : Mth.lerp(Math.min(1.0F, (float) effect.getDuration() / 40.0F), renderDistance, 20.0F);
                    fog.environmentalStart = distance * 0.75F;
                    fog.environmentalEnd = distance;
                    fog.skyEnd = distance;
                    fog.cloudEnd = distance;
                    fog.color = new Vector4f(0.8F, 0.6F, 0.4F, 1.0F);
                }
            }

        }
    }


}