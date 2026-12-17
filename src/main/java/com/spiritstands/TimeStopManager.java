package com.spiritstands;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class TimeStopManager {
    private record Frozen(UUID id, boolean noGrav, boolean aiOff) {}
    private static final class Stop { ServerWorld world; long end; final List<Frozen> frozen = new ArrayList<>(); }
    private static final List<Stop> STOPS = new ArrayList<>();

    private TimeStopManager() {}

    public static void start(ServerPlayerEntity p, int ticks, double radius) {
        ServerWorld w = p.getServerWorld();
        Stop s = new Stop();
        s.world = w;
        s.end = w.getTime() + ticks;
        for (Entity e : w.getEntitiesByClass(Entity.class, p.getBoundingBox().expand(radius),
                x -> x != p && !(x instanceof StandEntity) && !x.isSpectator() && !x.isRemoved())) {
            boolean aiOff = e instanceof MobEntity m && m.isAiDisabled();
            s.frozen.add(new Frozen(e.getUuid(), e.hasNoGravity(), aiOff));
            if (e instanceof MobEntity m) m.setAiDisabled(true);
            e.setNoGravity(true);
            if (e instanceof PlayerEntity pl) {
                pl.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, 6, false, false));
                pl.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, ticks, 128, false, false));
                pl.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, ticks, 9, false, false));
                pl.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, ticks, 9, false, false));
            }
        }
        STOPS.add(s);
        w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 2f, 0.5f);
        w.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 60, 3, 1.5, 3, 0.02);
    }

    public static void tick() {
        for (Stop s : new ArrayList<>(STOPS)) {
            boolean over = s.world.getTime() >= s.end;
            for (Frozen f : s.frozen) {
                Entity e = s.world.getEntity(f.id());
                if (e == null) continue;
                if (over) {
                    e.setNoGravity(f.noGrav());
                    if (e instanceof MobEntity m) m.setAiDisabled(f.aiOff());
                } else {
                    e.setVelocity(Vec3d.ZERO);
                    e.velocityModified = true;
                    e.setNoGravity(true);
                }
            }
            if (over) STOPS.remove(s);
        }
    }

    public static void clear() { STOPS.clear(); }
}
