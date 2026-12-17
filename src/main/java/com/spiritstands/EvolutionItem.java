package com.spiritstands;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class EvolutionItem extends Item {
    private final Stand from, to;

    public EvolutionItem(Settings settings, Stand from, Stand to) {
        super(settings); this.from = from; this.to = to;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        if (StandManager.getStand(sp) != from) {
            StandManager.msg(sp, "Bu eşya " + from.display + " gerektirir.");
            return TypedActionResult.fail(stack);
        }
        StandManager.setStand(sp, to);
        sp.sendMessage(Text.literal(from.display + " -> " + to.display + " evrildi!"), false);
        stack.decrementUnlessCreative(1, player);
        return TypedActionResult.success(stack);
    }
}
