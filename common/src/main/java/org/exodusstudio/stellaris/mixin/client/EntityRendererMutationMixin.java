package org.exodusstudio.stellaris.mixin.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.exodusstudio.stellaris.common.radiation.MutationLevelGetter;
import org.exodusstudio.stellaris.common.radiation.MutationState;
import org.exodusstudio.stellaris.common.registries.TagsRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class EntityRendererMutationMixin<T extends LivingEntity, S extends LivingEntityRenderState> {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    public void stellaris$setMutationState(T entity, S state, float partialTicks, CallbackInfo ci) {
        if (!entity.stellaris$hasDataAttachments(MutationState.ID)) {
            entity.stellaris$saveDataAttachments(MutationState.ID, MutationState.DEFAULT);
        }

        if(state instanceof MutationLevelGetter levelGetter && !entity.is(TagsRegistry.EntityTags.MUTATION_IMMUNE)) {
            MutationState mutationState = entity.stellaris$getDataAttachments(MutationState.ID, MutationState.class);
            levelGetter.setMutationState(mutationState);
        }

    }

}
