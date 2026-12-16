package com.example.mummymod.client;

import com.example.mummymod.MummyMod;
import com.example.mummymod.entity.MummyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MummyRenderer extends HumanoidMobRenderer<MummyEntity, MummyModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(MummyMod.MOD_ID, "textures/entity/mummy.png");
    private static final ResourceLocation GUARDIAN_TEXTURE =
            new ResourceLocation(MummyMod.MOD_ID, "textures/entity/mummy_guardian.png");

    public MummyRenderer(EntityRendererProvider.Context context) {
        super(context, new MummyModel(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(MummyEntity entity) {
        return entity.isGuardian() ? GUARDIAN_TEXTURE : TEXTURE;
    }

    /** Um pouco maior que o zumbi (10%). */
    @Override
    protected void scale(MummyEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.1F, 1.1F, 1.1F);
    }
}
