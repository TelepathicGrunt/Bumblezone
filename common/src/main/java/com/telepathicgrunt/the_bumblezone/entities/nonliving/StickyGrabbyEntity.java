package com.telepathicgrunt.the_bumblezone.entities.nonliving;

import com.mojang.datafixers.util.Pair;
import com.telepathicgrunt.the_bumblezone.enchantments.datacomponents.TugOfWarMarker;
import com.telepathicgrunt.the_bumblezone.items.datacomponents.StickyGrabbyData;
import com.telepathicgrunt.the_bumblezone.modinit.BzCriterias;
import com.telepathicgrunt.the_bumblezone.modinit.BzDataComponents;
import com.telepathicgrunt.the_bumblezone.modinit.BzEnchantments;
import com.telepathicgrunt.the_bumblezone.modinit.BzEntities;
import com.telepathicgrunt.the_bumblezone.modinit.BzItems;
import com.telepathicgrunt.the_bumblezone.modinit.BzSounds;
import com.telepathicgrunt.the_bumblezone.modinit.BzStats;
import com.telepathicgrunt.the_bumblezone.modinit.BzTags;
import com.telepathicgrunt.the_bumblezone.utils.CollisionUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.Optional;
import java.util.UUID;

public class StickyGrabbyEntity extends Projectile {
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER_ENTITY = SynchedEntityData.defineId(StickyGrabbyEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> ATTACHED_ENTITY_TARGET = SynchedEntityData.defineId(StickyGrabbyEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final EntityDataAccessor<Optional<BlockPos>> ATTACHED_BLOCK_TARGET = SynchedEntityData.defineId(StickyGrabbyEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Float> PULL_STRENGTH = SynchedEntityData.defineId(StickyGrabbyEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TRAVERSAL_STRENGTH = SynchedEntityData.defineId(StickyGrabbyEntity.class, EntityDataSerializers.FLOAT);

    public static byte PULL_TARGET_BYTE = (byte)243;
    public static byte PULL_OWNER_BYTE = (byte)244;
    public static int MAX_DISTANCE_FROM_OWNER = 2400;
    public static float MIN_DISTANCE_FROM_OWNER = 2.5F;
    public static float DEFAULT_THROW_STRENGTH = 0.9F;
    public static float DEFAULT_PULL_STRENGTH = 1F;
    public static float DEFAULT_TRAVERSAL_STRENGTH = 0.5F;

    private final InterpolationHandler interpolationHandler = new InterpolationHandler(this);

    public StickyGrabbyEntity(EntityType<? extends StickyGrabbyEntity> entityType, Level world) {
        super(entityType, world);
        this.entityData.set(PULL_STRENGTH, DEFAULT_PULL_STRENGTH);
        this.entityData.set(TRAVERSAL_STRENGTH, DEFAULT_TRAVERSAL_STRENGTH);
    }

    public StickyGrabbyEntity(Level level, Player player, double throwStrength, double pullStrength, double traversalStrength) {
        super(BzEntities.STICKY_GRABBY_ENTITY.get(), level);
        this.entityData.set(PULL_STRENGTH, (float)pullStrength);
        this.entityData.set(TRAVERSAL_STRENGTH, (float)traversalStrength);
        this.setOwner(player);
        this.setOwnerEntityUUID(player.getUUID());
        float xRot1 = player.getXRot();
        float yRot1 = player.getYRot();
        float yCos = Mth.cos(-yRot1 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float ySin = Mth.sin(-yRot1 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float xCos = -Mth.cos(-xRot1 * (float) (Math.PI / 180.0));
        float xSin = Mth.sin(-xRot1 * (float) (Math.PI / 180.0));
        double x1 = player.getX() - ySin * 0.3;
        double y1 = player.getEyeY();
        double z1 = player.getZ() - yCos * 0.3;
        this.snapTo(x1, y1, z1, yRot1, xRot1);
        Vec3 newMovement = new Vec3(-ySin * Math.abs(xCos), xSin, -yCos * Math.abs(xCos));
        double dist = newMovement.length();
        newMovement = newMovement.multiply(
                1.5f / dist + this.random.triangle(0.5, 0.0103365),
                1.5f / dist + this.random.triangle(0.5, 0.0103365),
                1.5f / dist + this.random.triangle(0.5, 0.0103365)
        ).scale(throwStrength);
        this.setDeltaMovement(newMovement);
        this.setYRot((float)(Mth.atan2(newMovement.x, newMovement.z) * 180.0F / (float)Math.PI));
        this.setXRot((float)(Mth.atan2(newMovement.y, newMovement.horizontalDistance()) * 180.0F / (float)Math.PI));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_ENTITY, Optional.empty());
        builder.define(ATTACHED_ENTITY_TARGET, Optional.empty());
        builder.define(ATTACHED_BLOCK_TARGET, Optional.empty());
        builder.define(PULL_STRENGTH, DEFAULT_PULL_STRENGTH);
        builder.define(TRAVERSAL_STRENGTH, DEFAULT_TRAVERSAL_STRENGTH);
    }

    public Optional<EntityReference<LivingEntity>> getOwnerEntityUUID() {
        return this.entityData.get(OWNER_ENTITY);
    }

    public void setOwnerEntityUUID(UUID ownerEntityUUID) {
        if (ownerEntityUUID == null) {
            this.entityData.set(OWNER_ENTITY, Optional.empty());
            return;
        }

        this.entityData.set(OWNER_ENTITY, Optional.of(EntityReference.of(ownerEntityUUID)));
    }

    public Optional<EntityReference<LivingEntity>> getAttachedEntityTargetUUID() {
        return this.entityData.get(ATTACHED_ENTITY_TARGET);
    }

    public void setAttachedEntityTargetUUID(UUID attachedEntityTargetUUID) {
        if (attachedEntityTargetUUID == null) {
            this.entityData.set(ATTACHED_ENTITY_TARGET, Optional.empty());
            return;
        }

        this.entityData.set(ATTACHED_ENTITY_TARGET, Optional.of(EntityReference.of(attachedEntityTargetUUID)));
    }

    public Optional<BlockPos> getAttachedBlockTargetPosition() {
        return this.entityData.get(ATTACHED_BLOCK_TARGET);
    }

    public void setAttachedBlockTargetPosition(BlockPos attachedBlockTargetPosition) {
        if (attachedBlockTargetPosition == null) {
            this.entityData.set(ATTACHED_ENTITY_TARGET, Optional.empty());
            return;
        }

        this.entityData.set(ATTACHED_BLOCK_TARGET, Optional.ofNullable(attachedBlockTargetPosition));
    }

    @Override
    protected AABB makeBoundingBox() {
        return super.makeBoundingBox().move(0, -0.1f, 0);
    }

    @Override
    public void tick() {
        Optional<EntityReference<LivingEntity>> ownerEntityUUID = this.getOwnerEntityUUID();
        if (ownerEntityUUID.isPresent()) {
            Entity owner = this.level().getEntity(ownerEntityUUID.get().getUUID());
            if (owner == null) {
                if (!this.level().isClientSide()) this.discard();
                return;
            }
            else if (owner instanceof Player player && shouldStopBeingThrown(player)) {
                if (!this.level().isClientSide()) this.discard();
                return;
            }
        }
        else {
            if (!this.level().isClientSide()) this.discard();
            return;
        }

        Optional<EntityReference<LivingEntity>> attachedEntityUuid = this.getAttachedEntityTargetUUID();
        if (attachedEntityUuid.isPresent()) {
            Entity attachedEntity = this.level().getEntity(attachedEntityUuid.get().getUUID());
            if (attachedEntity == null || attachedEntity.isRemoved() || !attachedEntity.canInteractWithLevel()) {
                this.setAttachedEntityTargetUUID(null);
                this.setNoGravity(false);
            }
            else {
                // Lock the hand to attached entity position at same spot fishing bobbers stick at
                this.setPos(attachedEntity.getX(), attachedEntity.getY(0.8), attachedEntity.getZ());
            }
        }

        Optional<BlockPos> attachedBlockTarget = this.getAttachedBlockTargetPosition();
        if (attachedBlockTarget.isPresent()) {
            this.setDeltaMovement(Vec3.ZERO);

            BlockState blockState = this.level().getBlockState(attachedBlockTarget.get());
            Entity owner = this.level().getEntity(ownerEntityUUID.get().getUUID());

            // Owner always exist here because we already checked for presence in world earlier
            if (blockState.getCollisionShape(level(), attachedBlockTarget.get(), CollisionContext.of(owner)).isEmpty()) {
                this.setAttachedBlockTargetPosition(null);
                this.setNoGravity(false);
            }
        }

        if (attachedBlockTarget.isEmpty() && attachedEntityUuid.isEmpty()) {
            this.getInterpolation().interpolate();
            super.tick();
            BlockPos blockPos = this.blockPosition();
            FluidState fluidState = this.level().getFluidState(blockPos);
            if (!this.onGround()) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, fluidState.isEmpty() ? -0.03 : -0.001, 0.0));
            }

            this.checkCollision();
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.applyEffectsFromBlocks();
            this.updateRotation();
            if (this.onGround() || this.horizontalCollision) {
                this.setDeltaMovement(Vec3.ZERO);
            }

            double inertia = 0.92;
            this.setDeltaMovement(this.getDeltaMovement().scale(inertia));
            this.reapplyPosition();
        }
    }

    private boolean shouldStopBeingThrown(Player owner) {
        if (owner.canInteractWithLevel()) {
            ItemStack selectedItem = owner.getMainHandItem();
            ItemStack selectedItemOffHand = owner.getOffhandItem();
            StickyGrabbyData stickyGrabbyData = selectedItem.get(BzDataComponents.STICKY_GRABBY_DATA.get());
            StickyGrabbyData stickyGrabbyDataOffHand = selectedItemOffHand.get(BzDataComponents.STICKY_GRABBY_DATA.get());

            if (stickyGrabbyData != null &&
                stickyGrabbyData.spawnedHand().isPresent() &&
                stickyGrabbyData.spawnedHand().get().equals(this.uuid))
            {
                if (this.tickCount > 5 && this.distanceTo(owner) < MIN_DISTANCE_FROM_OWNER) {
                    selectedItem.set(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData());
                    return true;
                }

                if (this.distanceToSqr(owner) <= MAX_DISTANCE_FROM_OWNER) {
                    return false;
                }

                selectedItem.set(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData());
            }
            else if (stickyGrabbyDataOffHand != null &&
                    stickyGrabbyDataOffHand.spawnedHand().isPresent() &&
                    stickyGrabbyDataOffHand.spawnedHand().get().equals(this.uuid))
            {
                if (this.tickCount > 5 && this.distanceTo(owner) < 3) {
                    selectedItemOffHand.set(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData());
                    return true;
                }

                if (this.distanceToSqr(owner) <= MAX_DISTANCE_FROM_OWNER) {
                    return false;
                }

                selectedItemOffHand.set(BzDataComponents.STICKY_GRABBY_DATA.get(), new StickyGrabbyData());
            }
        }


        return true;
    }

    public void pull() {
        if (this.getOwnerEntityUUID().isPresent()) {
            Entity owner = this.level().getEntity(this.getOwnerEntityUUID().get().getUUID());
            if (owner == null) {
                if (!this.level().isClientSide()) this.discard();
                return;
            }

            if (!this.level().isClientSide()) {
                if (this.getAttachedEntityTargetUUID().isPresent()) {
                    Entity attachedTarget = this.level().getEntity(this.getAttachedEntityTargetUUID().get().getUUID());
                    if (attachedTarget != null) {
                        this.pullEntity(attachedTarget, owner);
                        if (owner instanceof ServerPlayer serverPlayer) {
                            BzCriterias.STICKY_GRABBY_PULL_MOB.get().trigger(serverPlayer);
                            serverPlayer.awardStat(Stats.ITEM_USED.get(BzItems.STICKY_GRABBY.get()));
                        }
                        this.level().broadcastEntityEvent(this, PULL_TARGET_BYTE);
                    }
                    else {
                        this.setAttachedEntityTargetUUID(null);
                    }
                }
                else if (this.getAttachedBlockTargetPosition().isPresent()) {
                    this.pullOwner(owner);
                    if (owner instanceof ServerPlayer serverPlayer) {
                        if (this.getAttachedBlockTargetPosition().get().getY() - serverPlayer.position().y() > 5) {
                            BzCriterias.STICKY_GRABBY_PULL_OWNER.get().trigger(serverPlayer);
                        }
                        serverPlayer.awardStat(Stats.ITEM_USED.get(BzItems.STICKY_GRABBY.get()));
                    }
                    this.level().broadcastEntityEvent(this, PULL_OWNER_BYTE);
                }
                else {
                    if (!this.level().isClientSide()) this.discard();
                }
            }
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PULL_TARGET_BYTE && this.level().isClientSide() && this.getAttachedEntityTargetUUID().isPresent()) {
            Entity attachedTarget = this.level().getEntity(this.getAttachedEntityTargetUUID().get().getUUID());
            Entity owner = this.level().getEntity(this.getOwnerEntityUUID().get().getUUID());
            if (owner == null) {
                return;
            }

            if (attachedTarget instanceof Player player && player.isLocalPlayer() && owner != null) {
                this.pullEntity(player, owner);
            }
        }
        else if (id == PULL_OWNER_BYTE && this.level().isClientSide() && this.getAttachedBlockTargetPosition().isPresent()) {
            Entity owner = this.level().getEntity(this.getOwnerEntityUUID().get().getUUID());
            if (owner == null) {
                return;
            }

            if (owner instanceof Player player && player.isLocalPlayer()) {
                this.pullOwner(player);
            }
        }
        super.handleEntityEvent(id);
    }

    protected void pullEntity(Entity entity, Entity owner) {
        double sizeModifier = owner.getBoundingBox().getSize();
        double targetSize = entity.getBoundingBox().getSize();
        if (!entity.is(BzTags.STICKY_GRABBY_MAINTAIN_FULL_PULL_STRENGTH)) {
            if (targetSize > 0) {
                sizeModifier = sizeModifier * (1 / targetSize);
            }
            else {
                sizeModifier = 5;
            }
        }

        Vec3 delta = new Vec3(
                owner.getX() - this.getX(),
                owner.getY() - this.getY(),
                owner.getZ() - this.getZ()
        ).scale(0.065D * this.entityData.get(PULL_STRENGTH) * Math.min(sizeModifier, 10D));
        entity.setDeltaMovement(entity.getDeltaMovement().add(delta));
        if (owner instanceof Player player) {
            player.swing(player.getUsedItemHand());
        }
    }

    protected void pullOwner(Entity owner) {
        Vec3 delta = new Vec3(
                this.getX() - owner.getX(),
                this.getY() - owner.getY(),
                this.getZ() - owner.getZ()
        ).normalize();
        Vec3 scaledPull = delta.scale(this.entityData.get(TRAVERSAL_STRENGTH));
        owner.setDeltaMovement(owner.getDeltaMovement().add(scaledPull));
        if (owner instanceof Player player) {
            player.swing(player.getUsedItemHand());
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (entityHitResult.getEntity().is(BzTags.STICKY_GRABBY_CANNOT_ATTACH_TO_ENTITIES) || this.isInWater()) {
            return;
        }

        super.onHitEntity(entityHitResult);
        if (!this.level().isClientSide()) {
            this.setNoGravity(true);
            this.setAttachedEntityTargetUUID(entityHitResult.getEntity().getUUID());
            this.playSound(BzSounds.STICKY_GRABBY_STICKS.get(), 1.0F, (this.getRandom().nextFloat() * 0.1F) + 0.9F);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        BlockState state = this.level().getBlockState(hitResult.getBlockPos());
        if (state.is(BzTags.STICKY_GRABBY_CANNOT_ATTACH_TO_BLOCKS) || this.isInWater()) {
            return;
        }

        super.onHitBlock(hitResult);
        if (!this.level().isClientSide() && this.getAttachedBlockTargetPosition().isEmpty()) {
            this.setNoGravity(true);
            this.level().broadcastEntityEvent(this, (byte)3);
            this.setAttachedBlockTargetPosition(hitResult.getBlockPos());
            this.playSound(BzSounds.STICKY_GRABBY_STICKS.get(), 1.0F, (this.getRandom().nextFloat() * 0.1F) + 0.9F);
        }

        Vec3 oldPosition = this.position();
        Vec3 directionToEntity = oldPosition.subtract(hitResult.getLocation()).normalize().scale(0.25D); // hit location is center of block. We want to be 0.5 block off center.
        Vec3 targetLocation = hitResult.getLocation().add(directionToEntity);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 nearestPoint = nearestPointOnLine(oldPosition, this.position(), targetLocation);
        this.setPos(nearestPoint);
        this.setDeltaMovement(Vec3.ZERO);
    }

    private static Vec3 nearestPointOnLine(Vec3 source, Vec3 dest, Vec3 target) {
        double apx = target.x() - source.x();
        double apy = target.y() - source.y();
        double apz = target.z() - source.z();
        double abx = dest.x() - source.x();
        double aby = dest.y() - source.y();
        double abz = dest.z() - source.z();

        double ab3 = abx * abx + aby * aby + abz * abz;
        double ap_ab = apx * abx + apy * aby + apz * abz;
        double t = ap_ab / ab3;
        if (t < 0) {
            t = 0;
        }
        else if (t > 1) {
            t = 1;
        }
        return new Vec3(source.x() + abx * t, source.y() + aby * t, source.z() + abz * t);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public float getPickRadius() {
        double speed = this.getDeltaMovement().length();
        return (float) Math.max(speed, 8);
    }

    private void checkCollision() {
        if (this.tickCount <= 1) {
            return;
        }

        AABB collisionArea = this.getBoundingBox().expandTowards(this.getDeltaMovement());
        Level level = this.level();

        Entity firstCollidedEntity = CollisionUtils.getFirstEntityCollision(level, this, collisionArea, this::canHitEntity);
        if (firstCollidedEntity != null) {
            this.hitTargetOrDeflectSelf(new EntityHitResult(firstCollidedEntity));
            return;
        }

        BlockPos firstCollidedBlockPos = CollisionUtils.getFirstBlockCollision(level, this, collisionArea);
        if (firstCollidedBlockPos != null) {
            this.hitTargetOrDeflectSelf(new BlockHitResult(
                    firstCollidedBlockPos.getCenter(),
                    Direction.getApproximateNearest(this.getDeltaMovement()),
                    firstCollidedBlockPos,
                    false));
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return ((super.canHitEntity(entity) && !this.ownedBy(entity)) || (entity.isAlive() && entity instanceof ItemEntity))
                && !this.isPassengerOfSameVehicle(entity);
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return this.interpolationHandler;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < MAX_DISTANCE_FROM_OWNER * MAX_DISTANCE_FROM_OWNER;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.getOwnerEntityUUID().isPresent()) {
            output.store("ownerUUID", UUIDUtil.CODEC, this.getOwnerEntityUUID().get().getUUID());
        }
        if (this.getAttachedEntityTargetUUID().isPresent()) {
            output.store("attachedEntityUUID", UUIDUtil.CODEC, this.getAttachedEntityTargetUUID().get().getUUID());
        }
        if (this.getAttachedBlockTargetPosition().isPresent()) {
            output.store("attachedPosition", BlockPos.CODEC, this.getAttachedBlockTargetPosition().get());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setOwnerEntityUUID(input.read("ownerUUID", UUIDUtil.CODEC).orElse(null));
        this.setAttachedEntityTargetUUID(input.read("attachedEntityUUID", UUIDUtil.CODEC).orElse(null));
        this.setAttachedBlockTargetPosition(input.read("attachedPosition", BlockPos.CODEC).orElse(null));
    }
}