package org.exodusstudio.stellaris.mixin.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.exodusstudio.stellaris.common.radiation.MutationLevelGetter;
import org.exodusstudio.stellaris.common.radiation.MutationState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(HumanoidRenderState.class)
public class HumanoidRenderStateMixin implements MutationLevelGetter {

    @Unique
    private MutationState stellaris$MutationState = MutationState.DEFAULT;

    @Override
    public void setMutationState(MutationState state) {
        this.stellaris$MutationState = state;
    }

    @Override
    public MutationState getMutationState() {
        return stellaris$MutationState;
    }
}
