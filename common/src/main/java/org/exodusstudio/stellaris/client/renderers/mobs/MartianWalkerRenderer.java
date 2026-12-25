package org.exodusstudio.stellaris.client.renderers.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.exodusstudio.stellaris.common.entities.mobs.MartianWalkerEntity;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;
import org.jetbrains.annotations.NotNull;

public class MartianWalkerRenderer extends MobRenderer<MartianWalkerEntity, MartianWalkerRenderState, MartianWalkerModel> {
    private static final Identifier TEXTURE = IdentifierUtils.texture("entity/martian_walker");

    public MartianWalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new MartianWalkerModel(context.bakeLayer(MartianWalkerModel.LAYER_LOCATION)), 0.7F);
    }

    @Override
    public @NotNull MartianWalkerRenderState createRenderState() {
        return new MartianWalkerRenderState();
    }

    @Override
    public void extractRenderState(MartianWalkerEntity entity, MartianWalkerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);

        state.attackAnimationState.copyFrom(entity.attackAnimationState);
    }

    @Override
    public @NotNull Identifier getTextureLocation(MartianWalkerRenderState state) {
        return TEXTURE;
    }

    @Override
    protected AABB getBoundingBoxForCulling(MartianWalkerEntity entity) {
        return entity.getBoundingBox().inflate(1.0D);
    }
}
