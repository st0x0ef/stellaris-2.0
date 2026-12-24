package org.exodusstudio.stellaris.common.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.radiation.MutationState;
import org.exodusstudio.stellaris.common.utils.RadiationUtils;
import org.exodusstudio.stellaris.common.utils.Utils;

public class MutationEffect extends MobEffect {

    public MutationEffect() {
        super(MobEffectCategory.HARMFUL, Utils.getColorHexCode("green"));
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {

        // We add radiation
        MutationState mutationState = RadiationUtils.getMutationStateForEntity(entity);
        mutationState = mutationState.advance(Stellaris.CONFIG.radiationConfig.mutationProgressStep);
        entity.stellaris$saveDataAttachments(MutationState.ID, mutationState);

        return true;
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        MutationState mutationState = RadiationUtils.getMutationStateForEntity(entity);

        //Random target if the mutation progress is less than 5%
        if(mutationState.progress() < 0.05f) {
            mutationState = mutationState.randomizeTarget();
            entity.stellaris$saveDataAttachments(MutationState.ID, mutationState);
        }

    }

    //Every 20 ticks (1 second) apply the effect
    @Override
    public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplification) {
        return tickCount % Stellaris.CONFIG.radiationConfig.mutationProgressEveryTick == 0;
    }

}
