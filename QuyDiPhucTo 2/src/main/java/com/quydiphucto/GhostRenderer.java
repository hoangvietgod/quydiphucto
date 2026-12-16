package com.quydiphucto;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Mỗi con quỷ dùng mô hình người (64x64) với texture riêng: textures/entity/<id>.png */
public class GhostRenderer extends HumanoidMobRenderer<GhostEntity, HumanoidModel<GhostEntity>> {
    private final ResourceLocation texture;
    private final float scale;

    public GhostRenderer(EntityRendererProvider.Context ctx, GhostType g) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F * g.scale);
        this.texture = new ResourceLocation(QuyDiMod.MODID, "textures/entity/" + g.id + ".png");
        this.scale = g.scale;
    }

    @Override
    public ResourceLocation getTextureLocation(GhostEntity e) { return texture; }

    @Override
    protected void scale(GhostEntity e, PoseStack pose, float partial) {
        pose.scale(scale, scale, scale);
    }
}
