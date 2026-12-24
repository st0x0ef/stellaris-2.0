package org.exodusstudio.stellaris.common.entities.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MartianScorpionEntity extends Monster {
    private static final byte CLIENT_EVENT_CLAW_ATTACK = 70;
    private static final byte CLIENT_EVENT_TAIL_ATTACK = 71;

    private static final int MIN_SPAWN_HEIGHT = 110;
    private static final int ATTACK_HIT_TICK = 6;
    private static final int RETREAT_END_TICK = 18;
    private static final int ATTACK_DURATION = 30;
    private static final double LUNGE_RANGE = 4.5D;
    private static final double LUNGE_SPEED = 0.65D;
    private static final double LUNGE_STOP_DISTANCE = 1.1D;
    private static final double RETREAT_SPEED = 0.25D;
    private static final int STING_POISON_TICKS = 80;
    private static final int STING_PARTICLE_COUNT = 25;

    public final AnimationState clawAttackAnimationState = new AnimationState();
    public final AnimationState tailAttackAnimationState = new AnimationState();

    private int attackTicks = 0;
    private boolean tailAttack = false;

    public MartianScorpionEntity(EntityType<? extends MartianScorpionEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    public static boolean checkMartianScorpionSpawnRules(EntityType<MartianScorpionEntity> entityType, ServerLevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random) {
        return pos.getY() >= MIN_SPAWN_HEIGHT && Monster.checkAnyLightMonsterSpawnRules(entityType, level, spawnReason, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ScorpionAttackGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);

        if (this.attackTicks <= 0) {
            return;
        }

        LivingEntity target = this.getTarget();

        if (target == null) {
            this.attackTicks = 0;
            return;
        }

        int elapsedTicks = ATTACK_DURATION - --this.attackTicks;
        Vec3 toTarget = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        this.lookAt(target, 30.0F, 30.0F);

        if (elapsedTicks < ATTACK_HIT_TICK) {
            this.dash(toTarget.normalize(), Math.min(LUNGE_SPEED, toTarget.length() - LUNGE_STOP_DISTANCE));
        } else if (elapsedTicks == ATTACK_HIT_TICK) {
            if (this.isWithinMeleeAttackRange(target) && this.hasLineOfSight(target)) {
                this.doHurtTarget(level, target);
            }
        } else if (elapsedTicks <= RETREAT_END_TICK) {
            this.dash(toTarget.normalize().reverse(), RETREAT_SPEED);
        }
    }

    private void dash(Vec3 direction, double speed) {
        if (speed <= 0.0D || this.level().noCollision(this, this.getBoundingBox().move(direction).expandTowards(0.0D, -2.0D, 0.0D))) {
            return;
        }

        this.setDeltaMovement(direction.x * speed, this.getDeltaMovement().y, direction.z * speed);
    }

    private void startAttack() {
        this.attackTicks = ATTACK_DURATION;
        this.tailAttack = this.getRandom().nextBoolean();
        this.level().broadcastEntityEvent(this, this.tailAttack ? CLIENT_EVENT_TAIL_ATTACK : CLIENT_EVENT_CLAW_ATTACK);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == CLIENT_EVENT_CLAW_ATTACK) {
            this.tailAttackAnimationState.stop();
            this.clawAttackAnimationState.start(this.tickCount);
            return;
        }

        if (id == CLIENT_EVENT_TAIL_ATTACK) {
            this.clawAttackAnimationState.stop();
            this.tailAttackAnimationState.start(this.tickCount);
            return;
        }

        super.handleEntityEvent(id);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);

        if (hurt && this.tailAttack && target instanceof LivingEntity livingEntity) {
            MobEffectInstance poison = new MobEffectInstance(MobEffects.POISON, STING_POISON_TICKS, 0);
            level.sendParticles(poison.getParticleOptions(), target.getX(), target.getY(0.5D), target.getZ(), STING_PARTICLE_COUNT, target.getBbWidth() * 0.5D, target.getBbHeight() * 0.25D, target.getBbWidth() * 0.5D, 0.1D);
            livingEntity.addEffect(poison, this);
            this.playSound(SoundEvents.BEE_STING, 1.0F, 0.7F);
        }

        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 0.8F);
    }

    private static final class ScorpionAttackGoal extends MeleeAttackGoal {
        private final MartianScorpionEntity scorpion;

        private ScorpionAttackGoal(MartianScorpionEntity scorpion) {
            super(scorpion, 1.1D, true);
            this.scorpion = scorpion;
        }

        @Override
        public void tick() {
            if (this.scorpion.attackTicks <= 0) {
                super.tick();
            }
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.scorpion.distanceToSqr(target) <= LUNGE_RANGE * LUNGE_RANGE && this.scorpion.getSensing().hasLineOfSight(target)) {
                this.scorpion.getNavigation().stop();
                this.scorpion.startAttack();
            }
        }
    }
}
