package org.exodusstudio.stellaris.common.entities.mobs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class MartianWalkerEntity extends Monster {
    private static final byte CLIENT_EVENT_ATTACK = 70;
    private static final int ATTACK_HIT_TICK = 8;
    private static final float RIDDEN_SPEED_MULTIPLIER = 0.75F;

    public final AnimationState attackAnimationState = new AnimationState();

    private int hitTicks = 0;

    public MartianWalkerEntity(EntityType<? extends MartianWalkerEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WalkerAttackGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isVehicle() || player.isSecondaryUseActive() || this.getTarget() != null) {
            return super.mobInteract(player, hand);
        }

        if (!this.level().isClientSide() && player.startRiding(this)) {
            this.setPersistenceRequired();
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);

        this.setRot(player.getYRot(), player.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return new Vec3(player.xxa * 0.5F, 0.0D, player.zza <= 0.0F ? player.zza * 0.25F : player.zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * RIDDEN_SPEED_MULTIPLIER;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);

        if (this.hitTicks <= 0 || --this.hitTicks > 0) {
            return;
        }

        LivingEntity target = this.getTarget();

        if (target != null && this.isWithinMeleeAttackRange(target) && this.hasLineOfSight(target)) {
            this.doHurtTarget(level, target);
        }
    }

    private void startAttack() {
        this.hitTicks = ATTACK_HIT_TICK;
        this.level().broadcastEntityEvent(this, CLIENT_EVENT_ATTACK);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == CLIENT_EVENT_ATTACK) {
            this.attackAnimationState.start(this.tickCount);
            return;
        }

        super.handleEntityEvent(id);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.STRIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.STRIDER_DEATH;
    }

    private static final class WalkerAttackGoal extends MeleeAttackGoal {
        private final MartianWalkerEntity walker;

        private WalkerAttackGoal(MartianWalkerEntity walker) {
            super(walker, 1.2D, false);
            this.walker = walker;
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.canPerformAttack(target)) {
                this.resetAttackCooldown();
                this.walker.startAttack();
            }
        }
    }
}
