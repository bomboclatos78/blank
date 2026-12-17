package com.spiritstands;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class SpiritModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.STAND, StandEntityRenderer::new);

        int[] keys = {GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C};
        String[] names = {"summon", "ability1", "ability2", "ability3"};
        KeyBinding[] binds = new KeyBinding[4];
        for (int i = 0; i < 4; i++)
            binds[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.spiritstands." + names[i], keys[i], "category.spiritstands"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (int i = 0; i < 4; i++)
                while (binds[i].wasPressed())
                    if (client.player != null) ClientPlayNetworking.send(new AbilityPayload(i));
        });
    }
}
