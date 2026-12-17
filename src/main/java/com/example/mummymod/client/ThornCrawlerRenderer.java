package com.example.mummymod.client;

import com.example.mummymod.MummyMod;
import com.example.mummymod.entity.ThornCrawlerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ThornCrawlerRenderer extends MobRenderer<ThornCrawlerEntity, ThornCrawlerModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(MummyMod.MOD_ID, "textures/entity/thorn_crawler.png");

    public ThornCrawlerRenderer(EntityRendererProvider.Context context) {
        super(context, new ThornCrawlerModel(context.bakeLayer(ThornCrawlerModel.LAYER_LOCATION)), 1.0F);
        this.addLayer(new ThornGlowLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(ThornCrawlerEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(ThornCrawlerEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.1F, 1.1F, 1.1F);
    }
}
