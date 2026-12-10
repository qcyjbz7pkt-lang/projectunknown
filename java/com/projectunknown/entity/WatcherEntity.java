package com.projectunknown.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The mod's configurable figure. It is never saved with the world. */
public class WatcherEntity extends PathfinderMob {
    // Synced so the client knows which texture to draw.
    private static final EntityDataAccessor<Boolean> PALE =
            SynchedEntityData.defineId(WatcherEntity.class, EntityDataSerializers.BOOLEAN);

    private EntityConfig config = new EntityConfig();

    public WatcherEntity(EntityType<? extends WatcherEntity> type, Level level) {
        super(type, level);
    }

    public void configure(EntityConfig config) {
        this.config = config;
        entityData.set(PALE, config.look.equals("pale"));
        getAttribute(Attributes.SCALE).setBaseValue(config.scale);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(config.speed);
    }

    public boolean isPale() {
        return entityData.get(PALE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PALE, false);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (tickCount > config.lifetimeSeconds * 20) {
            vanish(level);
            return;
        }
        Player player = level.getNearestPlayer(this, 128);
        if (player == null) return;
        if (distanceTo(player) < config.vanishDistance) {
            vanish(level);
            return;
        }
        getLookControl().setLookAt(player, 30.0f, 30.0f);

        Vec3 toMe = getEyePosition().subtract(player.getEyePosition()).normalize();
        boolean watched = player.getLookAngle().dot(toMe) > 0.8 && player.hasLineOfSight(this);
        if (config.behaviour.equals("stalk") && !watched) {
            if (tickCount % 10 == 0) getNavigation().moveTo(player, 1.0);
        } else {
            getNavigation().stop();
            float yaw = (float) Math.toDegrees(Math.atan2(player.getZ() - getZ(), player.getX() - getX())) - 90.0f;
            setYRot(yaw);
            setYBodyRot(yaw);
        }
    }

    private void vanish(ServerLevel level) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 30, 0.3, 0.8, 0.3, 0.01);
        if (config.sound) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDERMAN_TELEPORT,
                    SoundSource.HOSTILE, 0.6f, 0.5f);
        }
        discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        vanish(level);
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
