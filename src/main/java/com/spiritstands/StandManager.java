package com.spiritstands;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.*;

public final class StandManager {
    public record Mark(UUID entity, Vec3d pos) {}
    public record Snap(Vec3d pos, float hp, RegistryKey<World> dim) {}

    private static final Set<UUID> SUMMONED = new HashSet<>();
    private static final Map<UUID, UUID> ENTITY = new HashMap<>();
    private static final Map<UUID, long[]> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Long> LOCKED = new HashMap<>();
    private static final Map<UUID, Long> INVULN = new HashMap<>();
    private static final Map<UUID, Long> REFLECT = new HashMap<>();
    private static final Set<UUID> DODGE = new HashSet<>();
    private static final Map<UUID, List<Mark>> MARKS = new HashMap<>();
    private static final Map<UUID, ArrayDeque<Snap>> HISTORY = new HashMap<>();

    private StandManager() {}

    public static void msg(ServerPlayerEntity p, String s) { p.sendMessage(Text.literal(s), true); }

    public static Stand getStand(ServerPlayerEntity p) {
        MinecraftServer server = p.getServer();
        if (server == null) return null;
        String id = StandData.get(server).stands.get(p.getUuid());
        return id == null ? null : Stand.byId(id);
    }

    public static void setStand(ServerPlayerEntity p, Stand s) {
        StandData d = StandData.get(p.getServer());
        UUID id = p.getUuid();
        if (s == null) { d.stands.remove(id); SUMMONED.remove(id); }
        else d.stands.put(id, s.id);
        d.markDirty();
        COOLDOWNS.remove(id); MARKS.remove(id); HISTORY.remove(id);
    }

    public static boolean isSummoned(UUID id) { return id != null && SUMMONED.contains(id); }
    public static boolean isSummoned(ServerPlayerEntity p) { return SUMMONED.contains(p.getUuid()); }
    public static UUID entityOf(UUID owner) { return ENTITY.get(owner); }

    public static Entity entity(ServerPlayerEntity p) {
        UUID eid = ENTITY.get(p.getUuid());
        return eid == null ? null : p.getServerWorld().getEntity(eid);
    }

    public static void punch(ServerPlayerEntity p, int ticks) {
        if (entity(p) instanceof StandEntity se) se.punch(ticks);
    }

    public static long[] cooldowns(ServerPlayerEntity p) { return COOLDOWNS.computeIfAbsent(p.getUuid(), k -> new long[3]); }
    public static List<Mark> marks(ServerPlayerEntity p) { return MARKS.computeIfAbsent(p.getUuid(), k -> new ArrayList<>()); }

    public static void invuln(ServerPlayerEntity p, int ticks) { INVULN.put(p.getUuid(), p.getServerWorld().getTime() + ticks); }
    public static void reflect(ServerPlayerEntity p, int ticks) { REFLECT.put(p.getUuid(), p.getServerWorld().getTime() + ticks); }
    public static void dodgeNext(ServerPlayerEntity p) { DODGE.add(p.getUuid()); }

    public static void lock(ServerPlayerEntity t, int ticks) {
        LOCKED.put(t.getUuid(), t.getServerWorld().getTime() + ticks);
        SUMMONED.remove(t.getUuid());
        msg(t, "Stand'in mühürlendi!");
    }

    public static void toggle(ServerPlayerEntity p) {
        Stand s = getStand(p);
        if (s == null) { msg(p, "Henüz bir Stand'in yok! Stand Arrow kullan."); return; }
        long now = p.getServerWorld().getTime();
        long lock = LOCKED.getOrDefault(p.getUuid(), 0L);
        if (lock > now) { msg(p, "Stand'in mühürlü: " + ((lock - now + 19) / 20) + " sn"); return; }
        if (SUMMONED.remove(p.getUuid())) { msg(p, "Stand geri çekildi."); return; }
        SUMMONED.add(p.getUuid());
        spawn(p, s);
        msg(p, s.display + "!");
    }

    private static void spawn(ServerPlayerEntity p, Stand s) {
        ServerWorld w = p.getServerWorld();
        StandEntity e = ModEntities.STAND.create(w);
        if (e == null) return;
        e.setOwner(p.getUuid());
        e.setStandId(s.id);
        e.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), p.getYaw(), p.getPitch());
        w.spawnEntity(e);
        ENTITY.put(p.getUuid(), e.getUuid());
    }

    public static void onJoin(ServerPlayerEntity p) {
        SUMMONED.remove(p.getUuid());
        ENTITY.remove(p.getUuid());
    }

    public static void tick(MinecraftServer server) {
        int t = server.getTicks();
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            UUID id = p.getUuid();
            if (!p.isAlive()) { SUMMONED.remove(id); continue; }
            Stand s = getStand(p);
            if (s == null) continue;
            if (SUMMONED.contains(id)) {
                if (t % 10 == 0) {
                    Entity e = entity(p);
                    if (e == null || !e.isAlive()) spawn(p, s);
                }
                if (t % 20 == 0) passive(p, s);
            }
            if (s == Stand.GENESIS_ZERO && t % 20 == 0) {
                ArrayDeque<Snap> q = HISTORY.computeIfAbsent(id, k -> new ArrayDeque<>());
                q.addLast(new Snap(p.getPos(), p.getHealth(), p.getServerWorld().getRegistryKey()));
                while (q.size() > 6) q.removeFirst();
            }
        }
    }

    private static void passive(ServerPlayerEntity p, Stand s) {
        switch (s) {
            case EMBER_TALON -> p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 60, 0, true, false));
            case ZENITH_RUSH -> p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0, true, false));
            default -> {}
        }
    }

    public static void rewind(ServerPlayerEntity p) {
        ArrayDeque<Snap> q = HISTORY.get(p.getUuid());
        Snap s = q == null ? null : q.peekFirst();
        if (s == null || !s.dim().equals(p.getServerWorld().getRegistryKey())) { msg(p, "Geri sarılacak bir an yok."); return; }
        p.requestTeleport(s.pos().x, s.pos().y, s.pos().z);
        p.fallDistance = 0;
        p.setHealth(Math.min(p.getMaxHealth(), Math.max(p.getHealth(), s.hp())));
        q.clear();
    }

    /** false dönerse hasar iptal edilir. */
    public static boolean allowDamage(ServerPlayerEntity p, DamageSource source, float amount) {
        if (source.isOf(DamageTypes.OUT_OF_WORLD) || source.isOf(DamageTypes.GENERIC_KILL)) return true;
        UUID id = p.getUuid();
        long now = p.getServerWorld().getTime();
        if (INVULN.getOrDefault(id, 0L) > now) return false;
        if (DODGE.remove(id)) return false;
        if (!SUMMONED.contains(id)) return true;
        Stand s = getStand(p);
        if (s == Stand.GENESIS_ZERO && p.getRandom().nextFloat() < 0.5f) return false;
        if (REFLECT.getOrDefault(id, 0L) > now) {
            if (source.getAttacker() instanceof LivingEntity a && a != p) {
                a.timeUntilRegen = 0;
                a.damage(p.getDamageSources().indirectMagic(p, p), amount);
            }
            return false;
        }
        return true;
    }

    public static void clear() {
        SUMMONED.clear(); ENTITY.clear(); COOLDOWNS.clear(); LOCKED.clear(); INVULN.clear();
        REFLECT.clear(); DODGE.clear(); MARKS.clear(); HISTORY.clear();
    }
}
