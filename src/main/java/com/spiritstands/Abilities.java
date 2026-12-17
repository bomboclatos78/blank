package com.spiritstands;

import com.spiritstands.StandManager.Mark;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public final class Abilities {
    private Abilities() {}

    public static void use(ServerPlayerEntity p, int slot) {
        if (slot == 0) { StandManager.toggle(p); return; }
        if (slot > 3) return;
        Stand s = StandManager.getStand(p);
        if (s == null) { StandManager.msg(p, "Henüz bir Stand'in yok! Stand Arrow kullan."); return; }
        if (!StandManager.isSummoned(p)) { StandManager.msg(p, "Önce Stand'ini çağır (R)."); return; }
        int i = slot - 1;
        long now = w(p).getTime();
        long[] cd = StandManager.cooldowns(p);
        if (now < cd[i]) { StandManager.msg(p, s.ability(i) + " beklemede: " + ((cd[i] - now + 19) / 20) + " sn"); return; }
        cd[i] = now + s.cooldown(i);
        StandManager.punch(p, 12);
        StandManager.msg(p, s.display + " - " + s.ability(i));
        switch (s) {
            case CHRONOS -> chronos(p, i);
            case CHRONOS_ASCENDANT -> ascendant(p, i);
            case VERDANT_GENESIS -> verdant(p, i);
            case GENESIS_ZERO -> genesisZero(p, i);
            case ASTRAL_TITAN -> titan(p, i);
            case CRIMSON_ECLIPSE -> eclipse(p, i);
            case BLAST_SPECTER -> specter(p, i);
            case EMBER_TALON -> ember(p, i);
            case EMERALD_WEAVER -> weaver(p, i);
            case PALE_SERPENT -> serpent(p, i);
            case LUNAR_INVERTER -> lunar(p, i);
            case ZENITH_RUSH -> zenith(p, i);
            case PARALLEL_HARE -> hare(p, i);
            case PARALLEL_HARE_ASCENDED -> hareAscended(p, i);
        }
    }

    // ---------- Stand'ler ----------

    private static void chronos(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> TimeStopManager.start(p, 100, 40);
            case 1 -> {
                for (int k = 0; k < 5; k++) Scheduler.later(k * 3 + 1, () -> {
                    beam(p, ParticleTypes.CRIT, 25);
                    LivingEntity t = target(p, 25);
                    if (t != null) hit(p, t, 3f);
                });
            }
            default -> {
                for (LivingEntity e : near(p, 6)) { hit(p, e, 10f); knock(p, e, 1.2); }
                fx(p, ParticleTypes.EXPLOSION, p.getPos().add(0, 1, 0), 6, 2, 0);
            }
        }
    }

    private static void ascendant(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> TimeStopManager.start(p, 180, 50);
            case 1 -> {
                for (LivingEntity e : near(p, 25)) {
                    eff(e, StatusEffects.WEAKNESS, 10, 1); eff(e, StatusEffects.SLOWNESS, 10, 1); eff(e, StatusEffects.NAUSEA, 10, 0);
                }
                eff(p, StatusEffects.STRENGTH, 10, 1); eff(p, StatusEffects.RESISTANCE, 10, 0);
            }
            default -> {
                for (int k = 0; k < 3; k++) Scheduler.later(k * 10 + 1, () -> {
                    for (LivingEntity e : near(p, 8)) hit(p, e, 6f);
                    fx(p, ParticleTypes.END_ROD, p.getPos().add(0, 1, 0), 40, 3, 0.1);
                });
            }
        }
    }

    private static void verdant(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                ServerWorld world = w(p);
                BlockPos c = p.getBlockPos();
                for (BlockPos pos : BlockPos.iterate(c.add(-4, -2, -4), c.add(4, 2, 4)))
                    BoneMealItem.useOnFertilizable(new ItemStack(Items.BONE_MEAL), world, pos.toImmutable());
                p.heal(6f);
                for (AnimalEntity an : world.getEntitiesByClass(AnimalEntity.class, p.getBoundingBox().expand(8), x -> true)) an.heal(6f);
                fx(p, ParticleTypes.HAPPY_VILLAGER, p.getPos().add(0, 1, 0), 40, 3, 0);
            }
            case 1 -> {
                LivingEntity t = target(p, 12);
                if (t != null) { hit(p, t, 6f); eff(t, StatusEffects.POISON, 5, 1); eff(t, StatusEffects.NAUSEA, 8, 0); }
            }
            default -> {
                for (int k = 0; k < 3; k++) {
                    Entity f = EntityType.FROG.create(w(p));
                    if (f != null) { f.refreshPositionAndAngles(p.getX() + (k - 1) * 1.2, p.getY(), p.getZ() + 1, 0, 0); w(p).spawnEntity(f); }
                }
                eff(p, StatusEffects.REGENERATION, 10, 1);
            }
        }
    }

    private static void genesisZero(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                LivingEntity t = target(p, 8);
                if (t != null) {
                    t.setVelocity(Vec3d.ZERO); t.velocityModified = true;
                    eff(t, StatusEffects.SLOWNESS, 5, 4); eff(t, StatusEffects.WEAKNESS, 5, 2);
                    hit(p, t, 4f);
                }
            }
            case 1 -> { for (LivingEntity e : near(p, 10)) { eff(e, StatusEffects.NAUSEA, 8, 0); eff(e, StatusEffects.POISON, 4, 1); hit(p, e, 3f); } }
            default -> StandManager.rewind(p);
        }
    }

    private static void titan(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                StandManager.punch(p, 45);
                for (int k = 0; k < 20; k++) Scheduler.later(k * 2 + 1, () -> {
                    if (!p.isAlive()) return;
                    fx(p, ParticleTypes.CRIT, p.getEyePos().add(p.getRotationVec(1f).multiply(2)), 6, 0.3, 0.2);
                    LivingEntity t = target(p, 5.5);
                    if (t != null) hit(p, t, 1.5f);
                });
            }
            case 1 -> {
                beam(p, ParticleTypes.ENCHANTED_HIT, 14);
                LivingEntity t = target(p, 14);
                if (t != null) { hit(p, t, 8f); knock(p, t, 0.8); }
            }
            default -> TimeStopManager.start(p, 40, 30);
        }
    }

    private static void eclipse(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                for (LivingEntity e : near(p, 30)) eff(e, StatusEffects.GLOWING, 10, 0);
                StandManager.dodgeNext(p);
            }
            case 1 -> {
                StandManager.invuln(p, 100);
                eff(p, StatusEffects.INVISIBILITY, 5, 0); eff(p, StatusEffects.SPEED, 5, 2);
                for (LivingEntity e : near(p, 20)) if (e instanceof MobEntity m) m.setTarget(null);
            }
            default -> {
                LivingEntity t = target(p, 4);
                if (t != null) { hit(p, t, 16f); fx(p, ParticleTypes.CRIT, t.getPos().add(0, 1, 0), 30, 0.5, 0.3); }
            }
        }
    }

    private static void specter(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                List<Mark> marks = StandManager.marks(p);
                if (marks.size() >= 10) marks.remove(0);
                LivingEntity t = target(p, 4);
                if (t != null) marks.add(new Mark(t.getUuid(), t.getPos()));
                else {
                    HitResult hr = p.raycast(5.0, 1.0f, false);
                    if (hr.getType() == HitResult.Type.BLOCK) marks.add(new Mark(null, hr.getPos()));
                    else { StandManager.msg(p, "Dokunacak bir şey yok."); return; }
                }
                fx(p, ParticleTypes.FLAME, p.getEyePos().add(p.getRotationVec(1f).multiply(3)), 10, 0.2, 0.01);
            }
            case 1 -> {
                List<Mark> marks = StandManager.marks(p);
                StandManager.invuln(p, 15);
                for (Mark m : new ArrayList<>(marks)) {
                    Vec3d pos = m.pos();
                    if (m.entity() != null) { Entity e = w(p).getEntity(m.entity()); if (e != null) pos = e.getPos().add(0, e.getHeight() / 2, 0); }
                    w(p).createExplosion(null, pos.x, pos.y, pos.z, 3.0f, World.ExplosionSourceType.MOB);
                }
                marks.clear();
            }
            default -> {
                LivingEntity best = null; double bd = 1e9;
                for (LivingEntity e : near(p, 30)) if (e instanceof Monster || e instanceof PlayerEntity) {
                    double d = e.squaredDistanceTo(p); if (d < bd) { bd = d; best = e; }
                }
                if (best == null) { StandManager.msg(p, "Hedef yok."); return; }
                final LivingEntity t = best;
                fx(p, ParticleTypes.SMOKE, t.getPos().add(0, 1, 0), 30, 0.5, 0.05);
                Scheduler.later(30, () -> { if (t.isAlive()) w(p).createExplosion(null, t.getX(), t.getBodyY(0.5), t.getZ(), 3f, World.ExplosionSourceType.MOB); });
            }
        }
    }

    private static void ember(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                beam(p, ParticleTypes.FLAME, 25);
                LivingEntity t = target(p, 25);
                if (t != null) { t.setOnFireFor(8); hit(p, t, 5f); }
            }
            case 1 -> {
                LivingEntity t = target(p, 20);
                if (t != null) { eff(t, StatusEffects.SLOWNESS, 4, 6); t.setOnFireFor(6); hit(p, t, 2f); }
            }
            default -> {
                for (LivingEntity e : near(p, 6)) { e.setOnFireFor(6); hit(p, e, 3f); }
                eff(p, StatusEffects.FIRE_RESISTANCE, 15, 0);
                fx(p, ParticleTypes.FLAME, p.getPos().add(0, 1, 0), 80, 3, 0.05);
            }
        }
    }

    private static void weaver(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                for (int k = 0; k < 3; k++) Scheduler.later(k * 3 + 1, () -> {
                    beam(p, ParticleTypes.HAPPY_VILLAGER, 30);
                    LivingEntity t = target(p, 30);
                    if (t != null) hit(p, t, 3.5f);
                });
            }
            case 1 -> {
                LivingEntity t = target(p, 20);
                if (t != null) {
                    Vec3d v = p.getPos().subtract(t.getPos()).normalize().multiply(1.6).add(0, 0.4, 0);
                    t.setVelocity(v); t.velocityModified = true;
                    eff(t, StatusEffects.SLOWNESS, 3, 2);
                }
            }
            default -> {
                for (LivingEntity e : near(p, 5)) { eff(e, StatusEffects.SLOWNESS, 8, 3); eff(e, StatusEffects.WEAKNESS, 8, 1); }
                eff(p, StatusEffects.RESISTANCE, 10, 0);
                fx(p, ParticleTypes.COMPOSTER, p.getPos().add(0, 1, 0), 60, 2.5, 0.05);
            }
        }
    }

    private static void serpent(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                LivingEntity t = target(p, 15);
                if (t != null) {
                    eff(t, StatusEffects.WEAKNESS, 15, 2); eff(t, StatusEffects.SLOWNESS, 15, 1); eff(t, StatusEffects.MINING_FATIGUE, 15, 2);
if (t instanceof PlayerEntity pl) {
    pl.dropItem(pl.getMainHandStack().copyAndEmpty(), false, true);
}
                }
            }
            case 1 -> {
                Vec3d d = p.getRotationVec(1f);
                for (int i = 1; i < 20; i++) fx(p, ParticleTypes.SQUID_INK, p.getEyePos().add(d.multiply(1 + i * 0.25)), 4, 0.3, 0.01);
                for (LivingEntity e : near(p, 6)) {
                    Vec3d to = e.getPos().add(0, e.getHeight() / 2, 0).subtract(p.getEyePos()).normalize();
                    if (to.dotProduct(d) > 0.6) { hit(p, e, 5f); eff(e, StatusEffects.WITHER, 4, 1); }
                }
            }
            default -> {
                LivingEntity t = target(p, 15);
                if (t instanceof ServerPlayerEntity sp && StandManager.getStand(sp) != null) StandManager.lock(sp, 600);
                else if (t != null) { eff(t, StatusEffects.BLINDNESS, 10, 0); eff(t, StatusEffects.NAUSEA, 10, 0); eff(t, StatusEffects.WEAKNESS, 10, 1); }
            }
        }
    }

    private static void lunar(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                LivingEntity t = target(p, 20);
                if (t != null) { t.setVelocity(0, 1.8, 0); t.velocityModified = true; eff(t, StatusEffects.LEVITATION, 2, 4); }
            }
            case 1 -> {
                for (LivingEntity e : near(p, 8)) eff(e, StatusEffects.LEVITATION, 2, 4);
                eff(p, StatusEffects.SLOW_FALLING, 6, 0);
                fx(p, ParticleTypes.PORTAL, p.getPos().add(0, 1, 0), 80, 3, 0.5);
            }
            default -> { eff(p, StatusEffects.JUMP_BOOST, 15, 4); eff(p, StatusEffects.SLOW_FALLING, 15, 0); eff(p, StatusEffects.SPEED, 15, 0); }
        }
    }

    private static void zenith(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> {
                eff(p, StatusEffects.SPEED, 15, 4); eff(p, StatusEffects.HASTE, 15, 2); eff(p, StatusEffects.JUMP_BOOST, 15, 1);
                w(p).setTimeOfDay(w(p).getTimeOfDay() + 3000);
            }
            case 1 -> {
                ServerWorld world = w(p);
                long t = world.getTimeOfDay();
                world.setTimeOfDay(t - t % 24000 + 24000);
                world.setWeather(12000, 0, false, false);
                p.heal(10f);
            }
            default -> {
                Vec3d d = p.getRotationVec(1f);
                for (int k = 0; k < 3; k++) Scheduler.later(k * 4 + 1, () -> {
                    for (LivingEntity e : near(p, 7)) {
                        Vec3d to = e.getPos().subtract(p.getPos());
                        double along = to.dotProduct(d);
                        if (along > 0 && to.subtract(d.multiply(along)).length() < 2.0) hit(p, e, 6f);
                    }
                });
                p.setVelocity(d.multiply(2.2)); p.velocityModified = true; p.fallDistance = 0;
            }
        }
    }

    private static void hare(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> hop(p, 10);
            case 1 -> {
                LivingEntity t = target(p, 20);
                if (t != null) {
                    Vec3d tp = t.getPos(), pp = p.getPos();
                    t.requestTeleport(pp.x, pp.y, pp.z);
                    p.requestTeleport(tp.x, tp.y, tp.z);
                }
            }
            default -> { eff(p, StatusEffects.INVISIBILITY, 10, 0); eff(p, StatusEffects.RESISTANCE, 4, 3); }
        }
    }

    private static void hareAscended(ServerPlayerEntity p, int a) {
        switch (a) {
            case 0 -> StandManager.reflect(p, 200);
            case 1 -> hop(p, 18);
            default -> {
                LivingEntity t = target(p, 25);
                if (t != null) { eff(t, StatusEffects.UNLUCK, 30, 4); eff(t, StatusEffects.WEAKNESS, 10, 0); eff(t, StatusEffects.SLOWNESS, 5, 0); hit(p, t, 5f); }
                eff(p, StatusEffects.LUCK, 30, 4);
            }
        }
    }

    // ---------- Yardımcılar ----------

    private static ServerWorld w(ServerPlayerEntity p) { return p.getServerWorld(); }

    private static void hop(ServerPlayerEntity p, int dist) {
        Vec3d d = p.getRotationVec(1f);
        Vec3d flat = new Vec3d(d.x, 0, d.z).normalize();
        for (int i = dist; i >= 2; i--) {
            Vec3d off = flat.multiply(i);
            Box b = p.getBoundingBox().offset(off);
            if (w(p).isSpaceEmpty(p, b)) {
                Vec3d pos = p.getPos().add(off);
                p.requestTeleport(pos.x, pos.y, pos.z);
                StandManager.invuln(p, 30);
                return;
            }
        }
        StandManager.msg(p, "Gidecek boşluk yok.");
    }

    private static LivingEntity target(ServerPlayerEntity p, double range) {
        Vec3d start = p.getEyePos();
        Vec3d dir = p.getRotationVec(1.0f);
        Vec3d end = start.add(dir.multiply(range));
        BlockHitResult bhr = w(p).raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
        double max = bhr.getType() == HitResult.Type.MISS ? range : bhr.getPos().distanceTo(start);
        Box box = p.getBoundingBox().stretch(dir.multiply(range)).expand(1.0);
        EntityHitResult r = ProjectileUtil.raycast(p, start, end, box,
                e -> e instanceof LivingEntity && e.isAlive() && !(e instanceof StandEntity) && !e.isSpectator(), range * range);
        if (r == null || r.getPos().distanceTo(start) > max) return null;
        return (LivingEntity) r.getEntity();
    }

    private static List<LivingEntity> near(ServerPlayerEntity p, double r) {
        return w(p).getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(r),
                e -> e != p && e.isAlive() && !(e instanceof StandEntity) && !e.isSpectator() && e.squaredDistanceTo(p) <= r * r);
    }

    private static void hit(ServerPlayerEntity p, LivingEntity t, float dmg) {
        t.timeUntilRegen = 0;
        t.damage(p.getDamageSources().indirectMagic(p, p), dmg);
    }

    private static void knock(ServerPlayerEntity p, LivingEntity t, double power) {
        Vec3d v = t.getPos().subtract(p.getPos()).normalize().multiply(power).add(0, 0.4, 0);
        t.setVelocity(v); t.velocityModified = true;
    }

    private static void eff(LivingEntity e, RegistryEntry<StatusEffect> ef, int sec, int amp) {
        e.addStatusEffect(new StatusEffectInstance(ef, sec * 20, amp));
    }

    private static void fx(ServerPlayerEntity p, ParticleEffect type, Vec3d pos, int n, double spread, double speed) {
        w(p).spawnParticles(type, pos.x, pos.y, pos.z, n, spread, spread, spread, speed);
    }

    private static void beam(ServerPlayerEntity p, ParticleEffect type, double range) {
        Vec3d s = p.getEyePos().add(0, -0.2, 0);
        Vec3d d = p.getRotationVec(1f);
        for (double t = 1; t < range; t += 0.5) fx(p, type, s.add(d.multiply(t)), 1, 0, 0);
    }
}
