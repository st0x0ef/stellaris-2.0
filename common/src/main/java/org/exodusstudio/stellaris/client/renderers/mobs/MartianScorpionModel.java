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

public class MartianScorpionModel extends EntityModel<MartianScorpionRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(IdentifierUtils.id("martian_scorpion"), "main");

    private static final float WALK_MILLIS_PER_STEP = 125.0F;
    private static final float ATTACK_LENGTH_MILLIS = 1000.0F;
    private static final float ATTACK_BLEND_MILLIS = 100.0F;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation clawAttackAnimation;
    private final KeyframeAnimation tailAttackAnimation;

    public MartianScorpionModel(ModelPart root) {
        super(root);

        this.idleAnimation = MartianScorpionAnimations.IDLE.bake(root);
        this.walkAnimation = MartianScorpionAnimations.WALK.bake(root);
        this.clawAttackAnimation = MartianScorpionAnimations.CLAW_ATTACK.bake(root);
        this.tailAttackAnimation = MartianScorpionAnimations.TAIL_ATTACK.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(24, 35).addBox(-3.0F, -1.4F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 17.4F, -1.0F));
        PartDefinition right_frontal_leg = body.addOrReplaceChild("right_frontal_leg", CubeListBuilder.create(), PartPose.offset(-3.0F, 0.1F, -2.0F));
        right_frontal_leg.addOrReplaceChild("right_frontal_leg_r1", CubeListBuilder.create().texOffs(30, 19).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        PartDefinition right_back_leg = body.addOrReplaceChild("right_back_leg", CubeListBuilder.create(), PartPose.offset(-3.0F, 0.1F, 2.0F));
        right_back_leg.addOrReplaceChild("right_back_leg_r1", CubeListBuilder.create().texOffs(30, 19).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
        PartDefinition frontal_leg = body.addOrReplaceChild("frontal_leg", CubeListBuilder.create(), PartPose.offset(0.0F, 0.1F, -3.0F));
        frontal_leg.addOrReplaceChild("frontal_leg_r1", CubeListBuilder.create().texOffs(30, 19).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        body.addOrReplaceChild("left_frontal_leg", CubeListBuilder.create().texOffs(30, 19).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, 0.1F, -2.0F));
        body.addOrReplaceChild("left_back_leg", CubeListBuilder.create().texOffs(30, 19).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, 0.1F, 2.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 19).addBox(-5.0F, -6.0F, -5.0F, 10.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.4F, -1.0F));
        PartDefinition back = head.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -4.0F, 0.0F, 12.0F, 8.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, 5.0F));
        PartDefinition tail_bottom = back.addOrReplaceChild("tail_bottom", CubeListBuilder.create().texOffs(46, 0).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 11.0F));
        PartDefinition tail_middle = tail_bottom.addOrReplaceChild("tail_middle", CubeListBuilder.create(), PartPose.offset(0.0F, -10.3F, 0.0F));
        tail_middle.addOrReplaceChild("tail_middle_r1", CubeListBuilder.create().texOffs(0, 46).addBox(-1.5F, -1.5F, -2.7F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
        PartDefinition tail_top = tail_middle.addOrReplaceChild("tail_top", CubeListBuilder.create(), PartPose.offset(0.0F, -1.2F, -10.5F));
        tail_top.addOrReplaceChild("stinger_r1", CubeListBuilder.create().texOffs(12, 47).addBox(3.5F, 2.0F, -1.5F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5F, 3.0F, -4.0F, -1.5708F, 0.0F, 0.0F));
        tail_top.addOrReplaceChild("tail_top_r1", CubeListBuilder.create().texOffs(0, 35).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 1.5708F, 0.0F, 3.1416F));
        head.addOrReplaceChild("left_pincher", CubeListBuilder.create().texOffs(18, 46).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(1.9F, -3.0F, -5.0F));
        PartDefinition right_pincher = head.addOrReplaceChild("right_pincher", CubeListBuilder.create(), PartPose.offset(-2.1F, -3.0F, -5.0F));
        right_pincher.addOrReplaceChild("right_pincher_r1", CubeListBuilder.create().texOffs(18, 46).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.1416F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(MartianScorpionRenderState state) {
        super.setupAnim(state);

        float attackWeight = this.applyAttack(this.clawAttackAnimation, state.clawAttackAnimationState, state.ageInTicks) + this.applyAttack(this.tailAttackAnimation, state.tailAttackAnimationState, state.ageInTicks);
        float walkWeight = Math.min(state.walkAnimationSpeed * 3.0F, 1.0F) * (1.0F - attackWeight);

        this.walkAnimation.apply((long) (state.walkAnimationPos * WALK_MILLIS_PER_STEP), walkWeight);
        this.idleAnimation.apply((long) (state.ageInTicks * 50.0F), 1.0F - attackWeight - walkWeight);
    }

    private float applyAttack(KeyframeAnimation animation, AnimationState animationState, float ageInTicks) {
        if (!animationState.isStarted()) {
            return 0.0F;
        }

        long millis = animationState.getTimeInMillis(ageInTicks);
        float weight = Mth.clamp(Math.min(millis, ATTACK_LENGTH_MILLIS - millis) / ATTACK_BLEND_MILLIS, 0.0F, 1.0F);
        animation.apply(millis, weight);
        return weight;
    }
}
