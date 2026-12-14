package com.abyssaldread;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The thing in the water. By day it sinks into the dark. At night it rises, circles
 * anyone who is near the sea, and periodically throws its whole body out of the water.
 */
public class LeviathanEntity extends AbyssSwimmer {
    private int breachCooldown = 300;
    private int biteCooldown = 0;
    private boolean airborne = false;
    private boolean leftWater = false;
    private int airTicks = 0;

    public LeviathanEntity(EntityType<? extends LeviathanEntity> type, Level level) {
        super(type, level);
        this.moveControl = new DirectSwimControl(this);
        this.xpReward = 500;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 800.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.FOLLOW_RANGE, 120.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 10.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LeviathanGoal());
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false,
                e -> !this.level().isDay() && this.distanceToSqr(e) < 90.0D * 90.0D));
    }

    // ---- behaviour -------------------------------------------------------------------

    private class LeviathanGoal extends Goal {
        LeviathanGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Level lvl = LeviathanEntity.this.level();
            boolean night = !lvl.isDay();
            double sea = lvl.getSeaLevel();
            LivingEntity target = LeviathanEntity.this.getTarget();
            Player nearest = lvl.getNearestPlayer(LeviathanEntity.this, 320.0D);
            double tx;
            double ty;
            double tz;
            double speed;
            if (night && target != null && target.isAlive()) {
                tx = target.getX();
                ty = target.getY();
                tz = target.getZ();
                speed = 1.6D;
                if (biteCooldown <= 0 && LeviathanEntity.this.distanceTo(target) < 11.0F) {
                    LeviathanEntity.this.swing(InteractionHand.MAIN_HAND);
                    LeviathanEntity.this.doHurtTarget(target);
                    biteCooldown = 30;
                }
            } else if (night && nearest != null) {
                double ang = (LeviathanEntity.this.tickCount + LeviathanEntity.this.getId() * 37) * 0.0035D;
                tx = nearest.getX() + Math.cos(ang) * 55.0D;
                tz = nearest.getZ() + Math.sin(ang) * 55.0D;
                ty = sea - 3.0D;
                speed = 0.9D;
            } else {
                tx = LeviathanEntity.this.getX();
                tz = LeviathanEntity.this.getZ();
                ty = sea - 38.0D;
                speed = 0.5D;
            }
            LeviathanEntity.this.getMoveControl().setWantedPosition(tx, ty, tz, speed);
        }
    }

    /** Straight-line steering through open water (no pathfinding needed for a thing this big). */
    private static class DirectSwimControl extends MoveControl {
        DirectSwimControl(Mob mob) {
            super(mob);
        }

        @Override
        public void tick() {
            if (this.operation != MoveControl.Operation.MOVE_TO || !this.mob.isInWater()) {
                return;
            }
            double dx = this.wantedX - this.mob.getX();
            double dy = this.wantedY - this.mob.getY();
            double dz = this.wantedZ - this.mob.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 1.0D) {
                return;
            }
            double a = 0.04D * this.speedModifier;
            this.mob.setDeltaMovement(this.mob.getDeltaMovement().add(dx / dist * a, dy / dist * a, dz / dist * a));
            float yaw = (float) (Mth.atan2(dz, dx) * 57.2957795D) - 90.0F;
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 3.0F));
            this.mob.yBodyRot = this.mob.getYRot();
            float pitch = -(float) (Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 57.2957795D);
            this.mob.setXRot(this.rotlerp(this.mob.getXRot(), Mth.clamp(pitch, -35.0F, 35.0F), 2.0F));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.biteCooldown > 0) {
            this.biteCooldown--;
        }
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        if (this.breachCooldown > 0) {
            this.breachCooldown--;
        }
        int sea = sl.getSeaLevel();
        if (!this.airborne) {
            if (this.breachCooldown <= 0 && !sl.isDay() && this.isInWater()
                    && this.getY() < sea - 1 && this.getY() > sea - 14) {
                Player p = sl.getNearestPlayer(this, 260.0D);
                if (p != null) {
                    Vec3 dir = new Vec3(p.getX() - this.getX(), 0.0D, p.getZ() - this.getZ()).normalize();
                    this.setDeltaMovement(dir.x * 0.7D, 1.55D, dir.z * 0.7D);
                    this.airborne = true;
                    this.leftWater = false;
                    this.airTicks = 0;
                    this.breachCooldown = 400 + this.random.nextInt(600);
                    this.splash(sl, 1.0F, true);
                }
            }
        } else {
            this.airTicks++;
            Vec3 v = this.getDeltaMovement();
            double hz = v.horizontalDistance();
            this.setXRot((float) (-(Mth.atan2(v.y, hz) * 57.2957795D)));
            if (hz > 0.01D) {
                float yaw = (float) (Mth.atan2(-v.x, v.z) * 57.2957795D);
                this.setYRot(yaw);
                this.yBodyRot = yaw;
                this.yHeadRot = yaw;
            }
            if (!this.isInWater()) {
                this.leftWater = true;
            } else if (this.leftWater && v.y < 0.0D) {
                this.airborne = false;
                this.splash(sl, 1.5F, false);
            }
            if (this.airTicks > 160) {
                this.airborne = false;
            }
        }
    }

    private void splash(ServerLevel sl, float scale, boolean roar) {
        sl.sendParticles(ParticleTypes.SPLASH, this.getX(), sl.getSeaLevel() + 0.5D, this.getZ(),
                (int) (250 * scale), 4.0D, 0.6D, 4.0D, 0.8D);
        sl.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), sl.getSeaLevel() - 2.0D, this.getZ(),
                80, 3.0D, 1.5D, 3.0D, 0.2D);
        sl.playSound(null, this.getX(), sl.getSeaLevel(), this.getZ(), SoundEvents.GENERIC_SPLASH,
                SoundSource.HOSTILE, 10.0F, 0.4F);
        if (roar) {
            sl.playSound(null, this.getX(), sl.getSeaLevel(), this.getZ(), SoundEvents.WARDEN_ROAR,
                    SoundSource.HOSTILE, 8.0F, 0.5F);
        }
    }

    // ---- misc ------------------------------------------------------------------------

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(36.0D);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 6.0F;
    }

    @Override
    public float getVoicePitch() {
        return 0.45F;
    }
}
