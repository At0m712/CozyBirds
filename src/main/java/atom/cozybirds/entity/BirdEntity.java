package atom.cozybirds.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

public abstract class BirdEntity extends Animal implements FlyingAnimal {
    private static final EntityDataAccessor<Boolean> DATA_PERCHED =
            SynchedEntityData.defineId(BirdEntity.class, EntityDataSerializers.BOOLEAN);

    public float flap;
    public float flapSpeed;
    public float oFlapSpeed;
    public float oFlap;
    public float flapping = 1.0F;
    public float nextFlap = 1.0F;

    private BlockPos perchPos = null;
    private int perchTicks = 0;

    protected float oFlightProgress = 0.0F;
    protected float flightProgress = 0.0F;

    protected float oBank = 0.0F;
    protected float bank = 0.0F;
    protected float oPitchTilt = 0.0F;
    protected float pitchTilt = 0.0F;

    protected BirdEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.COCOA, -1.0F);
    }

    public static AttributeSupplier.Builder createBirdAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.FLYING_SPEED, 0.4)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_PERCHED, false);
    }

    public boolean isPerched() {
        return this.entityData.get(DATA_PERCHED);
    }

    public void setPerched(boolean perched) {
        this.entityData.set(DATA_PERCHED, perched);
        if (perched) {
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    public void startPerching(BlockPos pos, int durationTicks) {
        this.perchPos = pos;
        this.perchTicks = durationTicks;
        this.setPerched(true);
        this.setDeltaMovement(Vec3.ZERO);
        this.moveTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, this.getYRot(), 0.0F);
    }

    public void stopPerching() {
        this.perchPos = null;
        this.perchTicks = 0;
        this.setPerched(false);
    }

    public static boolean isValidPerch(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return false;

        if (state.getBlock() instanceof FenceBlock ||
            state.getBlock() instanceof WallBlock ||
            state.getBlock() instanceof ChainBlock ||
            state.getBlock() instanceof LanternBlock) {
            return true;
        }

        if (state.getBlock() instanceof SlabBlock) {
            return state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
        }

        if (state.getBlock() instanceof StairBlock) {
            return true;
        }

        if (state.is(BlockTags.LEAVES)) {
            return true;
        }

        if (state.getBlock() instanceof RotatedPillarBlock) {
            return state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y;
        }

        return false;
    }

    public static Vec3 getPerchPosition(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        double yOffset = 1.0;

        if (state.getBlock() instanceof FenceBlock || state.getBlock() instanceof WallBlock) {
            yOffset = 1.5;
        } else if (state.getBlock() instanceof SlabBlock) {
            yOffset = (state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM) ? 0.5 : 1.0;
        } else if (state.getBlock() instanceof LanternBlock) {
            yOffset = 0.5625;
        } else if (state.getBlock() instanceof ChainBlock) {
            yOffset = 0.5;
        }

        return new Vec3(pos.getX() + 0.5, pos.getY() + yOffset, pos.getZ() + 0.5);
    }

    @Override
    public boolean isFlying() {
        return !this.onGround() && !this.isPerched();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        calculateFlapping();

        this.oFlightProgress = this.flightProgress;
        if (this.isFlying()) {
            this.flightProgress = Math.min(1.0F, this.flightProgress + 0.1F);
        } else {
            this.flightProgress = Math.max(0.0F, this.flightProgress - 0.1F);
        }

        this.oBank = this.bank;
        this.oPitchTilt = this.pitchTilt;
        if (this.isFlying()) {
            float yawDelta = Mth.wrapDegrees(this.getYRot() - this.yRotO);
            float targetBank = Mth.clamp(-yawDelta * 0.055F, -0.70F, 0.70F);
            this.bank = Mth.lerp(0.20F, this.bank, targetBank);

            Vec3 vel = this.getDeltaMovement();
            float targetPitch = (float) Mth.clamp(-vel.y * 1.5, -0.50, 0.50);
            this.pitchTilt = Mth.lerp(0.20F, this.pitchTilt, targetPitch);
        } else {
            this.bank = Mth.lerp(0.30F, this.bank, 0.0F);
            this.pitchTilt = Mth.lerp(0.30F, this.pitchTilt, 0.0F);
        }

        if (this.isPerched()) {
            this.setDeltaMovement(Vec3.ZERO);

            if (!this.level().isClientSide()) {
                if (this.perchPos == null || !isValidPerch(this.level(), this.perchPos)) {
                    stopPerching();
                    return;
                }

                this.perchTicks--;
                if (this.perchTicks <= 0) {
                    stopPerching();
                    return;
                }

                Player nearestPlayer = this.level().getNearestPlayer(this, 3.5);
                if (nearestPlayer != null && !nearestPlayer.isSpectator() && !nearestPlayer.isCreative()) {
                    if (this.random.nextFloat() < 0.25F) {
                        stopPerching();
                    }
                }
            }
        }
    }

    private void calculateFlapping() {
        this.oFlap = this.flap;
        this.oFlapSpeed = this.flapSpeed;

        boolean airborne = !this.onGround() && !this.isPerched() && !this.isPassenger();

        if (airborne) {
            float flapSpeedTarget = 1.0F;
            this.flapSpeed = Mth.lerp(0.3F, this.flapSpeed, flapSpeedTarget);

            float flapIncrement = 0.55F;
            this.flap += flapIncrement;
            this.flapping = (Mth.sin(this.flap) + 1.0F) * 0.5F;
        } else {
            this.flapSpeed = Mth.lerp(0.3F, this.flapSpeed, 0.0F);
            this.flapping = 0.0F;
        }
    }

    public float getFlapAngle(float partialTick) {
        return Mth.lerp(partialTick, this.oFlap, this.flap);
    }

    public float getFlapSpeed(float partialTick) {
        return Mth.lerp(partialTick, this.oFlapSpeed, this.flapSpeed);
    }

    public float getFlightProgress(float partialTick) {
        return Mth.lerp(partialTick, this.oFlightProgress, this.flightProgress);
    }

    public float getBank(float partialTick) {
        return Mth.lerp(partialTick, this.oBank, this.bank);
    }

    public float getPitchTilt(float partialTick) {
        return Mth.lerp(partialTick, this.oPitchTilt, this.pitchTilt);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isPerched()) {
            stopPerching();
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return false;
    }

    @Override
    public boolean canBeLeashed(net.minecraft.world.entity.player.Player player) {
        return !this.isFlying() && !this.isPerched();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.PARROT_STEP, 0.15F, 1.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Perched", this.isPerched());
        if (this.perchPos != null) {
            tag.putInt("PerchX", this.perchPos.getX());
            tag.putInt("PerchY", this.perchPos.getY());
            tag.putInt("PerchZ", this.perchPos.getZ());
            tag.putInt("PerchTicks", this.perchTicks);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setPerched(tag.getBoolean("Perched"));
        if (tag.contains("PerchX")) {
            this.perchPos = new BlockPos(tag.getInt("PerchX"), tag.getInt("PerchY"), tag.getInt("PerchZ"));
            this.perchTicks = tag.getInt("PerchTicks");
        }
    }
}
