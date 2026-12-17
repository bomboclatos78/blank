package com.spiritstands;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.UUID;

public class StandEntity extends PathAwareEntity {
    private static final TrackedData<Optional<UUID>> OWNER =
            DataTracker.registerData(StandEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<String> STAND =
            DataTracker.registerData(StandEntity.class, TrackedDataHandlerRegistry.STRING);
    private int punchTicks;

    public StandEntity(EntityType<? extends StandEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(OWNER, Optional.empty());
        builder.add(STAND, "chronos");
    }

    public UUID getOwnerUuid() { return dataTracker.get(OWNER).orElse(null); }
    public void setOwner(UUID id) { dataTracker.set(OWNER, Optional.ofNullable(id)); }
    public String getStandId() { return dataTracker.get(STAND); }
    public void setStandId(String id) { dataTracker.set(STAND, id); }
    public void punch(int ticks) { punchTicks = Math.max(punchTicks, ticks); }

    @Override public boolean shouldSave() { return false; }
    @Override public boolean isAttackable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override protected void pushAway(Entity entity) {}
    @Override public boolean isFireImmune() { return true; }
    @Override public boolean canHaveStatusEffect(StatusEffectInstance effect) { return false; }
    @Override public boolean damage(DamageSource source, float amount) { return false; }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        UUID ownerId = getOwnerUuid();
        PlayerEntity po = ownerId == null ? null : getWorld().getPlayerByUuid(ownerId);
        if (!(po instanceof ServerPlayerEntity owner) || !owner.isAlive()
                || !StandManager.isSummoned(ownerId) || !getUuid().equals(StandManager.entityOf(ownerId))) {
            discard();
            return;
        }
        Stand st = StandManager.getStand(owner);
        if (st == null) { discard(); return; }
        if (!st.id.equals(getStandId())) setStandId(st.id);

        double yaw = Math.toRadians(owner.getYaw());
        Vec3d fwd = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d base = owner.getPos();
        Vec3d target;
        double speed;
        if (punchTicks > 0) {
            target = base.add(fwd.multiply(1.5)).add(0, 0.1, 0);
            speed = 0.8;
            if (punchTicks % 3 == 0) swingHand(Hand.MAIN_HAND);
            punchTicks--;
        } else {
            target = base.add(fwd.multiply(-0.9)).add(right.multiply(0.8)).add(0, 0.35 + Math.sin(age * 0.1) * 0.08, 0);
            speed = 0.45;
        }
        Vec3d cur = getPos().squaredDistanceTo(target) > 64 ? target : getPos().lerp(target, speed);
        refreshPositionAndAngles(cur.x, cur.y, cur.z, owner.getYaw(), owner.getPitch());
        setHeadYaw(owner.getYaw());
        setBodyYaw(owner.getYaw());
        setVelocity(Vec3d.ZERO);
    }
}
