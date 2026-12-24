package org.exodusstudio.stellaris.client.renderers.mobs;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class MartianScorpionRenderState extends LivingEntityRenderState {
    public final AnimationState clawAttackAnimationState = new AnimationState();
    public final AnimationState tailAttackAnimationState = new AnimationState();
}
