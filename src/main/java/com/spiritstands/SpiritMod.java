package com.spiritstands;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class SpiritMod implements ModInitializer {
    public static final String MOD_ID = "spiritstands";

    public static Identifier id(String path) { return Identifier.of(MOD_ID, path); }

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();

        PayloadTypeRegistry.playC2S().register(AbilityPayload.ID, AbilityPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AbilityPayload.ID,
                (payload, ctx) -> Abilities.use(ctx.player(), payload.slot()));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Scheduler.tick();
            TimeStopManager.tick();
            StandManager.tick(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> {
            StandManager.clear(); TimeStopManager.clear(); Scheduler.clear();
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> StandManager.onJoin(handler.player));

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity p) return StandManager.allowDamage(p, source, amount);
            return true;
        });

        // Stand çağrılıyken yakın dövüş hasarına bonus
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
            if (!(source.getAttacker() instanceof ServerPlayerEntity p) || !source.isOf(DamageTypes.PLAYER_ATTACK)) return;
            if (!StandManager.isSummoned(p) || entity instanceof StandEntity) return;
            Stand s = StandManager.getStand(p);
            if (s == null) return;
            entity.timeUntilRegen = 0;
            entity.damage(p.getDamageSources().indirectMagic(p, p), s.power);
            StandManager.punch(p, 8);
        });

        CommandRegistrationCallback.EVENT.register(StandCommand::register);
    }
}
