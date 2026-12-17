package com.spiritstands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Arrays;

public final class StandCommand {
    private StandCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> d, CommandRegistryAccess reg, CommandManager.RegistrationEnvironment env) {
        d.register(CommandManager.literal("stand").requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.literal("give")
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                                .then(CommandManager.argument("stand", StringArgumentType.word())
                                        .suggests((c, b) -> CommandSource.suggestMatching(Arrays.stream(Stand.values()).map(x -> x.id), b))
                                        .executes(c -> {
                                            ServerPlayerEntity t = EntityArgumentType.getPlayer(c, "target");
                                            Stand s = Stand.byId(StringArgumentType.getString(c, "stand"));
                                            if (s == null) { c.getSource().sendError(Text.literal("Bilinmeyen stand.")); return 0; }
                                            StandManager.setStand(t, s);
                                            c.getSource().sendFeedback(() -> Text.literal(t.getName().getString() + " -> " + s.display), true);
                                            return 1;
                                        }))))
                .then(CommandManager.literal("remove")
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                                .executes(c -> {
                                    StandManager.setStand(EntityArgumentType.getPlayer(c, "target"), null);
                                    return 1;
                                })))
                .then(CommandManager.literal("list").executes(c -> {
                    for (Stand s : Stand.values())
                        c.getSource().sendFeedback(() -> Text.literal(s.id + " - " + s.display), false);
                    return 1;
                })));

        d.register(CommandManager.literal("standinfo").executes(c -> {
            ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
            Stand s = StandManager.getStand(p);
            if (s == null) { c.getSource().sendFeedback(() -> Text.literal("Stand'in yok."), false); return 0; }
            c.getSource().sendFeedback(() -> Text.literal(s.display + " | Yakın dövüş bonusu: +" + s.power
                    + "\nZ: " + s.ability(0) + "\nX: " + s.ability(1) + "\nC: " + s.ability(2) + "\nR: çağır/geri çek"), false);
            return 1;
        }));
    }
}
