package com.spiritstands;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class StandEntityRenderer extends BipedEntityRenderer<StandEntity, BipedEntityModel<StandEntity>> {
    public StandEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 0.0f);
    }

    @Override
    public Identifier getTexture(StandEntity entity) {
        return SpiritMod.id("textures/entity/" + entity.getStandId() + ".png");
    }
}
