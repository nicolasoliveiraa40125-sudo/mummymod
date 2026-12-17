package com.example.mummymod.client;

import com.example.mummymod.MummyMod;
import com.example.mummymod.entity.ThornCrawlerEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/** Camada brilhante (olhos, fresta do peito e veias das orelhas), como no Warden. */
public class ThornGlowLayer extends EyesLayer<ThornCrawlerEntity, ThornCrawlerModel> {
    private static final RenderType GLOW = RenderType.eyes(
            new ResourceLocation(MummyMod.MOD_ID, "textures/entity/thorn_crawler_glow.png"));

    public ThornGlowLayer(RenderLayerParent<ThornCrawlerEntity, ThornCrawlerModel> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return GLOW;
    }
}
