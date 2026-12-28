package com.vintagerpg;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RocketEntity extends Projectile {
    private static final int LIFETIME = 100;
    private int life;

    public RocketEntity(EntityType<? extends RocketEntity> type, Level level) {
        super(type, level);
    }

    public RocketEntity(Level level, LivingEntity owner) {
        this(VintageRpg.ROCKET_ENTITY.get(), level);
        setOwner(owner);
        setPos(owner.getX(), owner.getEyeY() - 0.2, owner.getZ());
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();

        if (!level().isClientSide) {
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                detonate(impactPoint(hit, motion));
                return;
            }
            if (++life > LIFETIME || isInWater()) {
                detonate(position());
                return;
            }
        } else if (tickCount > 1) {
            trail(motion);
        }

        updateRotation();
        setPos(getX() + motion.x, getY() + motion.y, getZ() + motion.z);
        setDeltaMovement(motion.x, motion.y - 0.008, motion.z);
    }

    private Vec3 impactPoint(HitResult hit, Vec3 motion) {
        if (hit instanceof EntityHitResult entityHit) {
            Entity target = entityHit.getEntity();
            return target.getBoundingBox().inflate(0.3)
                    .clip(position(), position().add(motion))
                    .orElse(target.getBoundingBox().getCenter());
        }
        // чуть отступить от блока, чтобы взрыв не оказался внутри него
        return hit.getLocation().subtract(motion.normalize().scale(0.15));
    }

    private void trail(Vec3 motion) {
        Vec3 dir = motion.normalize();
        for (int i = 0; i < 4; i++) {
            Vec3 p = position().subtract(motion.scale(i / 4.0)).subtract(dir.scale(0.6));
            level().addParticle(ParticleTypes.FLAME, true, p.x, p.y + 0.2, p.z,
                    -dir.x * 0.08, -dir.y * 0.08, -dir.z * 0.08);
            level().addParticle(ParticleTypes.LARGE_SMOKE, true, p.x, p.y + 0.2, p.z,
                    random.nextGaussian() * 0.01, 0.01, random.nextGaussian() * 0.01);
        }
        level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, getX(), getY() + 0.2, getZ(), 0, 0.01, 0);
    }

    private void detonate(Vec3 at) {
        ServerLevel level = (ServerLevel) level();
        Level.ExplosionInteraction interaction = VintageRpg.DESTROY_BLOCKS.get()
                ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE;
        // урон по радиусу мобам и игрокам, отбрасывание; владелец тоже получает урон
        level.explode(this, at.x, at.y, at.z, VintageRpg.POWER.get().floatValue(), interaction);
        level.playSound(null, at.x, at.y, at.z, VintageRpg.EXPLODE.get(), SoundSource.PLAYERS, 8.0F, 1.0F);
        burst(level, ParticleTypes.EXPLOSION_EMITTER, at, 2, 0.8, 0.0);
        burst(level, ParticleTypes.FLAME, at, 120, 0.3, 0.3);
        burst(level, ParticleTypes.LARGE_SMOKE, at, 100, 1.0, 0.12);
        burst(level, ParticleTypes.LAVA, at, 30, 0.6, 0.0);
        burst(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, at, 25, 1.2, 0.04);
        discard();
    }

    private static void burst(ServerLevel level, ParticleOptions type, Vec3 at, int count, double spread, double speed) {
        for (ServerPlayer player : level.players()) {
            level.sendParticles(player, type, true, at.x, at.y, at.z, count, spread, spread, spread, speed);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Life", life);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        life = tag.getInt("Life");
    }
}
