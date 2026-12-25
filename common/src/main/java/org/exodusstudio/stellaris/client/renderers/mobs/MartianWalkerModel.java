package org.exodusstudio.stellaris.client.renderers.mobs;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import org.exodusstudio.stellaris.common.utils.IdentifierUtils;

public class MartianWalkerModel extends EntityModel<MartianWalkerRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(IdentifierUtils.id("martian_walker"), "main");

    private static final float WALK_MILLIS_PER_STEP = 160.0F;
    private static final float ATTACK_LENGTH_MILLIS = 1000.0F;
    private static final float ATTACK_BLEND_MILLIS = 100.0F;

    private final ModelPart head;
    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation attackAnimation;

    public MartianWalkerModel(ModelPart root) {
        super(root);

        this.head = root.getChild("body").getChild("head");
        this.idleAnimation = MartianWalkerAnimations.IDLE.bake(root);
        this.walkAnimation = MartianWalkerAnimations.WALK.bake(root);
        this.attackAnimation = MartianWalkerAnimations.ATTACK.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.4667F, -9.1667F, -5.2F, 19.0F, 9.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.1667F, 9.1667F, -3.8F));
        body.addOrReplaceChild("crest_r1", CubeListBuilder.create().texOffs(4, 37).addBox(-9.0F, 0.0F, -2.5F, 12.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.0667F, -12.6667F, 2.9F, 0.0F, -1.5708F, -1.5708F));
        PartDefinition hinder_body = body.addOrReplaceChild("hinder_body", CubeListBuilder.create().texOffs(0, 20).addBox(-5.5F, -3.5F, 0.0F, 11.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0333F, -4.6667F, 5.8F));
        hinder_body.addOrReplaceChild("hinder_leg", CubeListBuilder.create().texOffs(51, 41).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 18.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 10.1F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(18, 47).addBox(-5.0F, -3.5F, -6.1F, 10.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5333F, -4.2667F, -5.1F));
        PartDefinition right_pincher = head.addOrReplaceChild("right_pincher", CubeListBuilder.create(), PartPose.offset(2.0F, 5.4F, -3.0F));
        right_pincher.addOrReplaceChild("right_pincher_r1", CubeListBuilder.create().texOffs(1, 54).addBox(-1.0F, -2.0F, 0.1F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition left_pincher = head.addOrReplaceChild("left_pincher", CubeListBuilder.create(), PartPose.offset(-2.0F, 5.4F, -3.0F));
        left_pincher.addOrReplaceChild("left_pincher_r1", CubeListBuilder.create().texOffs(1, 54).addBox(-1.0F, -2.0F, 0.1F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 3.1416F, 0.0F));
        PartDefinition right_antenna = head.addOrReplaceChild("right_antenna", CubeListBuilder.create(), PartPose.offset(4.0F, -3.4F, -2.5F));
        right_antenna.addOrReplaceChild("right_antenna_r1", CubeListBuilder.create().texOffs(-9, 44).addBox(-1.5F, 0.0F, -9.1F, 8.0F, 0.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition left_antenna = head.addOrReplaceChild("left_antenna", CubeListBuilder.create(), PartPose.offset(-4.0F, -3.4F, -2.5F));
        left_antenna.addOrReplaceChild("left_antenna_r1", CubeListBuilder.create().texOffs(-9, 44).addBox(-1.5F, 0.0F, -9.1F, 8.0F, 0.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 3.1416F, 0.0F));
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(42, 20).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.8F, 8.0F, -2.5F));
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(42, 20).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(5.2F, 8.0F, -2.5F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(MartianWalkerRenderState state) {
        super.setupAnim(state);

        float attackWeight = this.applyAttack(state.attackAnimationState, state.ageInTicks);
        float walkWeight = Math.min(state.walkAnimationSpeed * 3.0F, 1.0F) * (1.0F - attackWeight);

        this.walkAnimation.apply((long) (state.walkAnimationPos * WALK_MILLIS_PER_STEP), walkWeight);
        this.idleAnimation.apply((long) (state.ageInTicks * 50.0F), 1.0F - attackWeight - walkWeight);

        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
    }

    private float applyAttack(AnimationState animationState, float ageInTicks) {
        if (!animationState.isStarted()) {
            return 0.0F;
        }

        long millis = animationState.getTimeInMillis(ageInTicks);
        float weight = Mth.clamp(Math.min(millis, ATTACK_LENGTH_MILLIS - millis) / ATTACK_BLEND_MILLIS, 0.0F, 1.0F);
        this.attackAnimation.apply(millis, weight);
        return weight;
    }
}
