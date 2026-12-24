package org.exodusstudio.stellaris.client.renderers.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.exodusstudio.stellaris.common.entities.mobs.MartianScorpionEntity;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.jetbrains.annotations.NotNull;

public class MartianScorpionRenderer extends MobRenderer<MartianScorpionEntity, MartianScorpionRenderState, MartianScorpionModel> {
    private static final Identifier TEXTURE = IdentifierUtils.texture("entity/martian_scorpion");

    public MartianScorpionRenderer(EntityRendererProvider.Context context) {
        super(context, new MartianScorpionModel(context.bakeLayer(MartianScorpionModel.LAYER_LOCATION)), 0.7F);
    }

    @Override
    public @NotNull MartianScorpionRenderState createRenderState() {
        return new MartianScorpionRenderState();
    }

    @Override
    public void extractRenderState(MartianScorpionEntity entity, MartianScorpionRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);

        state.clawAttackAnimationState.copyFrom(entity.clawAttackAnimationState);
        state.tailAttackAnimationState.copyFrom(entity.tailAttackAnimationState);
    }

    @Override
    public @NotNull Identifier getTextureLocation(MartianScorpionRenderState state) {
        return TEXTURE;
    }

    @Override
    protected AABB getBoundingBoxForCulling(MartianScorpionEntity entity) {
        return entity.getBoundingBox().inflate(1.0D);
    }
}
