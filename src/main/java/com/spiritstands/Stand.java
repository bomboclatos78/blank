package com.spiritstands;

import net.minecraft.util.math.random.Random;
import java.util.ArrayList;
import java.util.List;

public enum Stand {
    CHRONOS("chronos", "Chronos", 3f, false, "Time Halt (5sn)", 30, "Blade Volley", 8, "Crushing Wheel", 15),
    CHRONOS_ASCENDANT("chronos_ascendant", "Chronos Ascendant", 5f, true, "Long Halt (9sn)", 45, "Reality Rewrite", 30, "Heaven Pulse", 12),
    VERDANT_GENESIS("verdant_genesis", "Verdant Genesis", 2f, false, "Life Bloom", 10, "Life Surge Shot", 8, "Frog Bloom", 20),
    GENESIS_ZERO("genesis_zero", "Genesis Zero", 4f, true, "Nullify Strike", 10, "Overgrowth Wave", 25, "Rewind (5sn)", 30),
    ASTRAL_TITAN("astral_titan", "Astral Titan", 4f, false, "Meteor Barrage", 10, "Star Lance", 6, "Stellar Freeze (2sn)", 35),
    CRIMSON_ECLIPSE("crimson_eclipse", "Crimson Eclipse", 3f, false, "Foresight", 20, "Vanish (5sn)", 30, "Piercing Fist", 10),
    BLAST_SPECTER("blast_specter", "Blast Specter", 2f, false, "Charge Touch", 2, "Detonate", 3, "Seeker Bomb", 25),
    EMBER_TALON("ember_talon", "Ember Talon", 2f, false, "Fire Lance", 6, "Flame Bind", 10, "Inferno Ring", 20),
    EMERALD_WEAVER("emerald_weaver", "Emerald Weaver", 1f, false, "Gem Volley", 8, "Tendril Grab", 8, "Thorn Barrier", 25),
    PALE_SERPENT("pale_serpent", "Pale Serpent", 2f, false, "Memory Melt", 20, "Acid Spray", 10, "Stand Seal", 45),
    LUNAR_INVERTER("lunar_inverter", "Lunar Inverter", 3f, true, "Gravity Flip", 10, "Inversion Field", 25, "Gravity Shift", 30),
    ZENITH_RUSH("zenith_rush", "Zenith Rush", 4f, true, "Accelerate", 40, "Skip to Dawn", 60, "Blade Dash", 8),
    PARALLEL_HARE("parallel_hare", "Parallel Hare", 3f, false, "Rift Hop", 8, "Rift Swap", 12, "Cloak Fold", 30),
    PARALLEL_HARE_ASCENDED("parallel_hare_ascended", "Parallel Hare Ascended", 4f, true, "Fortune Barrier", 40, "Great Rift Hop", 8, "Misfortune", 30);

    public final String id;
    public final String display;
    public final float power;
    public final boolean evolved;
    private final String[] abilities;
    private final int[] cooldowns;

    Stand(String id, String display, float power, boolean evolved, String a1, int c1, String a2, int c2, String a3, int c3) {
        this.id = id; this.display = display; this.power = power; this.evolved = evolved;
        this.abilities = new String[]{a1, a2, a3};
        this.cooldowns = new int[]{c1 * 20, c2 * 20, c3 * 20};
    }

    public String ability(int i) { return abilities[i]; }
    public int cooldown(int i) { return cooldowns[i]; }

    public static Stand byId(String id) {
        for (Stand s : values()) if (s.id.equals(id)) return s;
        return null;
    }

    public static Stand randomBase(Random r) {
        List<Stand> l = new ArrayList<>();
        for (Stand s : values()) if (!s.evolved) l.add(s);
        return l.get(r.nextInt(l.size()));
    }
}
