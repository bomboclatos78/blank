package com.spiritstands;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEntities {
    public static final EntityType<StandEntity> STAND = Registry.register(Registries.ENTITY_TYPE, SpiritMod.id("stand"),
            EntityType.Builder.create(StandEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6f, 1.8f).maxTrackingRange(10).trackingTickInterval(1)
                    .build("stand"));

    public static void register() {
        FabricDefaultAttributeRegistry.register(STAND, StandEntity.createAttributes());
    }
}
