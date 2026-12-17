package com.spiritstands;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StandData extends PersistentState {
    public final Map<UUID, String> stands = new HashMap<>();

    public static final PersistentState.Type<StandData> TYPE =
            new PersistentState.Type<>(StandData::new, StandData::fromNbt, null);

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound m = new NbtCompound();
        stands.forEach((k, v) -> m.putString(k.toString(), v));
        nbt.put("stands", m);
        return nbt;
    }

    public static StandData fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        StandData d = new StandData();
        NbtCompound m = nbt.getCompound("stands");
        for (String k : m.getKeys()) d.stands.put(UUID.fromString(k), m.getString(k));
        return d;
    }

    public static StandData get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "spiritstands_data");
    }
}
