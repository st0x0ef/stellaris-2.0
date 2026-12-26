package org.exodusstudio.stellaris.common.entities.projectiles;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.exodusstudio.stellaris.common.registries.DamageTypesRegistry;
import org.exodusstudio.stellaris.common.registries.EntityTypesRegistry;

public class BiofluxProjectile extends ThrowableProjectile {

    private static final EntityDataAccessor<Integer> AMOUNT = SynchedEntityData.defineId(BiofluxProjectile.class, EntityDataSerializers.INT);
    private static final int PARTICLE_COLOR = 0x31B732;

    public BiofluxProjectile(EntityType<? extends BiofluxProjectile> type, Level level) {
        super(type, level);
    }

    public BiofluxProjectile(Level level, LivingEntity shooter, int amount) {
        super(EntityTypesRegistry.BIOFLUX_PROJECTILE.get(), shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ(), level);
        this.setOwner(shooter);
        this.entityData.set(AMOUNT, amount);
    }

    public int getAmount() {
        return this.entityData.get(AMOUNT);
    }

    private float getDamage() {
        return 1.0F + this.getAmount() / 125.0F;
    }

    private int getNauseaDuration() {
        return 100 + this.getAmount() * 2 / 5;
    }

    private double getKnockback() {
        return this.getAmount() / 500.0D;
    }

    private double getCloudRadius() {
        return 0.03D + this.getAmount() / 1500.0D;
    }

    private DustParticleOptions getParticle() {
        return new DustParticleOptions(PARTICLE_COLOR, 0.8F + this.getAmount() / 400.0F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(AMOUNT, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("amount", this.getAmount());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(AMOUNT, input.getIntOr("amount", 0));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.tickCount > 1) {
            this.spawnCloudParticles();
        }
    }

    private void spawnCloudParticles() {
        DustParticleOptions particle = this.getParticle();
        double radius = this.getCloudRadius();
        int count = 3 + this.getAmount() / 20;
        for (int i = 0; i < count; i++) {
            Vec3 position = this.getPosition((i + 1.0F) / count).add(0.0D, this.getBbHeight() / 2.0D, 0.0D);
            this.level().addParticle(particle, true, false,
                position.x + this.random.nextGaussian() * radius,
                position.y + this.random.nextGaussian() * radius,
                position.z + this.random.nextGaussian() * radius,
                0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            DamageSource source = DamageTypesRegistry.source(serverLevel, DamageTypesRegistry.BIOFLUX, this, this.getOwner());
            if (result.getEntity().hurtServer(serverLevel, source, this.getDamage()) && result.getEntity() instanceof LivingEntity target) {
                target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, this.getNauseaDuration(), 0), this.getOwner());
                this.pushBack(target);
            }
        }
    }

    private void pushBack(LivingEntity target) {
        double strength = this.getKnockback() * Math.max(0.0D, 1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        Vec3 push = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize().scale(strength);
        if (push.lengthSqr() > 0.0D) {
            target.push(push.x, 0.1D, push.z);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            double spread = this.getCloudRadius() * 1.5D;
            serverLevel.sendParticles(this.getParticle(), this.getX(), this.getY(), this.getZ(), 8 + this.getAmount() / 10, spread, spread, spread, 0.0D);
            this.playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.0F, 1.0F);
            this.discard();
        }
    }
}
