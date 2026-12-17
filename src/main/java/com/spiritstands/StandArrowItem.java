package com.spiritstands;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class StandArrowItem extends Item {
    public StandArrowItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        if (StandManager.getStand(sp) != null) {
            StandManager.msg(sp, "Zaten bir Stand'in var.");
            return TypedActionResult.fail(stack);
        }
        Stand s = Stand.randomBase(world.random);
        StandManager.setStand(sp, s);
        sp.damage(world.getDamageSources().magic(), 2f);
        sp.sendMessage(Text.literal("Stand'in uyandı: " + s.display + "  (R ile çağır)"), false);
        stack.decrementUnlessCreative(1, player);
        return TypedActionResult.success(stack);
    }
}
