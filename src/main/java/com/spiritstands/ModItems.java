package com.spiritstands;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Rarity;

public final class ModItems {
    public static final Item STAND_ARROW = reg("stand_arrow", new StandArrowItem(new Item.Settings().maxCount(16).rarity(Rarity.RARE)));
    public static final Item ASCENSION_ARROW = reg("ascension_arrow", evo(Stand.VERDANT_GENESIS, Stand.GENESIS_ZERO));
    public static final Item CHRONO_CORE = reg("chrono_core", evo(Stand.CHRONOS, Stand.CHRONOS_ASCENDANT));
    public static final Item RIFT_RELIC = reg("rift_relic", evo(Stand.PARALLEL_HARE, Stand.PARALLEL_HARE_ASCENDED));
    public static final Item SERPENT_SEED = reg("serpent_seed", evo(Stand.PALE_SERPENT, Stand.LUNAR_INVERTER));
    public static final Item ZENITH_SHARD = reg("zenith_shard", evo(Stand.LUNAR_INVERTER, Stand.ZENITH_RUSH));

    private static Item evo(Stand from, Stand to) {
        return new EvolutionItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC), from, to);
    }

    private static Item reg(String name, Item item) {
        return Registry.register(Registries.ITEM, SpiritMod.id(name), item);
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> {
            e.add(STAND_ARROW); e.add(ASCENSION_ARROW); e.add(CHRONO_CORE);
            e.add(RIFT_RELIC); e.add(SERPENT_SEED); e.add(ZENITH_SHARD);
        });
    }
}
