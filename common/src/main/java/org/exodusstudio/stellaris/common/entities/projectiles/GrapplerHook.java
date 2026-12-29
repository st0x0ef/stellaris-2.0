package org.exodusstudio.stellaris.common.entities.projectiles;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.exodusstudio.stellaris.Stellaris;
import org.exodusstudio.stellaris.common.items.GrapplerItem;
import org.exodusstudio.stellaris.common.registries.EntityTypesRegistry;

public class GrapplerHook extends Projectile {

    private static final EntityDataAccessor<Integer> HOOKED_ENTITY = SynchedEntityData.defineId(GrapplerHook.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ANCHORED = SynchedEntityData.defineId(GrapplerHook.class, EntityDataSerializers.BOOLEAN);
    private static final int MIN_PULL_TIMEOUT = 60;
    private static final double PULL_TIMEOUT_PER_BLOCK = 2.0D;
    private static final int CHUNK_EDGE_MARGIN = 8;
    private static final double PULL_SPEED = 1.5D;
    private static final double PULL_ACCELERATION = 0.3D;
    private static final double BEAM_RADIUS = 0.15D;
    private static final double BEAM_SEARCH_MARGIN = 5.0D;
    private static final double BLOCK_STOP_DISTANCE = 1.5D;
    private static final double ENTITY_STOP_DISTANCE = 2.5D;

    private BlockPos anchorPos = BlockPos.ZERO;
    private int pullTicks = 0;
    private int pullTimeout = MIN_PULL_TIMEOUT;
    private boolean ownerWasSneaking = false;

    public GrapplerHook(EntityType<? extends GrapplerHook> type, Level level) {
        super(type, level);
    }

    public GrapplerHook(Level level, LivingEntity shooter) {
        super(EntityTypesRegistry.GRAPPLER_HOOK.get(), level);
        this.setPos(shooter.getEyePosition());
        this.setOwner(shooter);
        this.ownerWasSneaking = shooter.isShiftKeyDown();
    }

    public boolean isAnchored() {
        return this.entityData.get(ANCHORED);
    }

    public boolean hasHookedEntity() {
        return this.entityData.get(HOOKED_ENTITY) > 0;
    }

    private Entity getHookedEntity() {
        return this.hasHookedEntity() ? this.level().getEntity(this.entityData.get(HOOKED_ENTITY) - 1) : null;
    }

    private static double getPullStrength(LivingEntity target) {
        return Math.max(0.0D, 1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(HOOKED_ENTITY, 0);
        builder.define(ANCHORED, false);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double range = this.getType().clientTrackingRange() * 16.0D;
        return distance < range * range;
    }

    @Override
    public void tick() {
        super.tick();
        Player owner = this.getOwner() instanceof Player player ? player : null;
        if (!this.level().isClientSide() && this.shouldRelease(owner)) {
            this.discard();
            return;
        }
        if (owner == null) {
            return;
        }
        if (!this.level().isClientSide() && this.isBeamHit(owner)) {
            this.breakHook();
            return;
        }

        if (this.isAnchored()) {
            this.setDeltaMovement(Vec3.ZERO);
            this.pullOwner(owner);
        } else if (this.hasHookedEntity()) {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.getHookedEntity() instanceof LivingEntity target) {
                this.setPos(target.getBoundingBox().getCenter());
                this.pullTarget(target, owner);
            }
        } else {
            this.fly();
        }
    }

    private boolean shouldRelease(Player owner) {
        if (owner == null || !owner.isAlive() || owner.level() != this.level() || !GrapplerItem.isHolding(owner)) {
            return true;
        }

        boolean sneaking = owner.isShiftKeyDown();
        boolean startedSneaking = sneaking && !this.ownerWasSneaking;
        this.ownerWasSneaking = sneaking;
        if (startedSneaking) {
            return true;
        }

        if (this.isAnchored()) {
            return ++this.pullTicks > this.pullTimeout || owner.isPassenger() || this.level().getBlockState(this.anchorPos).isAir();
        }
        if (this.hasHookedEntity()) {
            Entity target = this.getHookedEntity();
            return ++this.pullTicks > this.pullTimeout || target == null || !target.isAlive() || target.isPassenger();
        }
        double range = this.getMaxRange(owner);
        return this.distanceToSqr(owner) > range * range;
    }

    private double getMaxRange(Player owner) {
        int range = Stellaris.CONFIG.grapplerConfig.grapplerMaxDistance;
        if (!(owner instanceof ServerPlayer player)) {
            return range;
        }

        PlayerList players = player.level().getServer().getPlayerList();
        int serverChunks = Math.min(players.getViewDistance(), players.getSimulationDistance());
        int clientChunks = Math.min(player.requestedViewDistance(), this.getType().clientTrackingRange());
        return Math.min(range, Math.min(serverChunks, clientChunks) * 16 - CHUNK_EDGE_MARGIN);
    }

    private void startPull() {
        this.pullTimeout = this.getOwner() == null ? MIN_PULL_TIMEOUT : Math.max(MIN_PULL_TIMEOUT, Mth.ceil(this.distanceTo(this.getOwner()) * PULL_TIMEOUT_PER_BLOCK));
        this.setDeltaMovement(Vec3.ZERO);
        this.needsSync = true;
    }

    private void fly() {
        HitResult result = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (result.getType() == HitResult.Type.MISS) {
            this.setPos(this.position().add(this.getDeltaMovement()));
            return;
        }

        this.setPos(result.getLocation());
        if (!this.level().isClientSide()) {
            this.hitTargetOrDeflectSelf(result);
        }
    }

    private void pullOwner(Player owner) {
        owner.resetFallDistance();
        Vec3 path = this.position().subtract(owner.getBoundingBox().getCenter());
        if (path.length() <= BLOCK_STOP_DISTANCE) {
            if (!this.level().isClientSide()) {
                this.discard();
            }
        } else if (owner.isLocalInstanceAuthoritative()) {
            owner.setDeltaMovement(owner.getDeltaMovement().lerp(path.normalize().scale(PULL_SPEED), PULL_ACCELERATION));
        }
    }

    private void pullTarget(LivingEntity target, Player owner) {
        target.resetFallDistance();
        Vec3 path = owner.position().subtract(target.position());
        boolean arrived = path.length() <= ENTITY_STOP_DISTANCE + target.getBbWidth() / 2.0D;
        if (target.isLocalInstanceAuthoritative()) {
            Vec3 movement = arrived ? target.getDeltaMovement().scale(0.3D) : target.getDeltaMovement().lerp(path.normalize().scale(PULL_SPEED * getPullStrength(target)), PULL_ACCELERATION);
            if (!arrived && target.horizontalCollision) {
                movement = new Vec3(movement.x, Math.max(movement.y, 0.4D), movement.z);
            }
            target.setDeltaMovement(movement);
        }
        if (arrived && !this.level().isClientSide()) {
            this.discard();
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurtClient(DamageSource source) {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableToBase(source)) {
            return false;
        }

        this.breakHook();
        return true;
    }

    private void breakHook() {
        this.playSound(SoundEvents.CHAIN_BREAK, 3.0F, 1.2F);
        this.discard();
    }

    private boolean isBeamHit(Player owner) {
        Vec3 muzzle = GrapplerItem.getMuzzlePosition(owner, 1.0F);
        AABB searchArea = new AABB(muzzle, this.position()).inflate(BEAM_SEARCH_MARGIN);
        return this.level().getEntitiesOfClass(Projectile.class, searchArea, projectile -> this.canCutBeam(projectile, owner)).stream().anyMatch(projectile -> this.crossesBeam(muzzle, projectile))
                || this.level().players().stream().anyMatch(player -> player != owner && this.swingsAtBeam(muzzle, player));
    }

    private boolean canCutBeam(Projectile projectile, Player owner) {
        Entity shooter = projectile.getOwner();
        return !(projectile instanceof GrapplerHook) && (shooter == null || shooter != owner && shooter != this.getHookedEntity());
    }

    private boolean crossesBeam(Vec3 muzzle, Projectile projectile) {
        Vec3 previous = new Vec3(projectile.xo, projectile.yo, projectile.zo);
        return previous.distanceToSqr(projectile.position()) > 1.0E-4D && distanceBetweenSegments(muzzle, this.position(), previous, projectile.position()) <= BEAM_RADIUS + projectile.getBbWidth() / 2.0D;
    }

    private boolean swingsAtBeam(Vec3 muzzle, Player player) {
        if (player.isSpectator() || !player.swinging || player.swingTime > 0) {
            return false;
        }

        Vec3 reach = player.pick(player.entityInteractionRange(), 1.0F, false).getLocation();
        return distanceBetweenSegments(muzzle, this.position(), player.getEyePosition(), reach) <= BEAM_RADIUS;
    }

    private static double distanceBetweenSegments(Vec3 startA, Vec3 endA, Vec3 startB, Vec3 endB) {
        Vec3 a = endA.subtract(startA);
        Vec3 b = endB.subtract(startB);
        Vec3 offset = startA.subtract(startB);
        double aa = a.lengthSqr();
        double bb = b.lengthSqr();
        double ab = a.dot(b);
        double aOffset = a.dot(offset);
        double bOffset = b.dot(offset);
        double determinant = aa * bb - ab * ab;

        double alongA = determinant > 1.0E-7D ? Mth.clamp((ab * bOffset - bb * aOffset) / determinant, 0.0D, 1.0D) : 0.0D;
        double alongB = bb > 1.0E-7D ? Mth.clamp((ab * alongA + bOffset) / bb, 0.0D, 1.0D) : 0.0D;
        alongA = aa > 1.0E-7D ? Mth.clamp((ab * alongB - aOffset) / aa, 0.0D, 1.0D) : 0.0D;
        return startA.add(a.scale(alongA)).distanceTo(startB.add(b.scale(alongB)));
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        Entity owner = this.getOwner();
        if (!(entity instanceof LivingEntity) || entity == owner || entity.isPassenger() || !super.canHitEntity(entity)) {
            return false;
        }
        return !(entity instanceof Player target) || !(owner instanceof Player player) || player.canHarmPlayer(target);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (result.isWorldBorderHit()) {
            this.discard();
            return;
        }

        this.anchorPos = result.getBlockPos();
        this.entityData.set(ANCHORED, true);
        this.startPull();
        this.playSound(SoundEvents.CHAIN_PLACE, 3.0F, 1.2F);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity target && getPullStrength(target) > 0.0D) {
            this.entityData.set(HOOKED_ENTITY, target.getId() + 1);
            this.startPull();
            this.playSound(SoundEvents.LEAD_TIED, 3.0F, 1.2F);
        } else {
            this.playSound(SoundEvents.CHAIN_HIT, 3.0F, 0.8F);
            this.discard();
        }
    }
}
