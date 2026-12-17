package com.example.mummymod.client;

import com.example.mummymod.MummyMod;
import com.example.mummymod.entity.ThornCrawlerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Modelo próprio: corpo baixo de pedra, cabeça com presas, dorso cheio de espinhos e cauda espinhosa. */
public class ThornCrawlerModel extends EntityModel<ThornCrawlerEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(MummyMod.MOD_ID, "thorn_crawler"), "main");

    private static final int SPIKE_COUNT = 10;

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart legFrontRight;
    private final ModelPart legFrontLeft;
    private final ModelPart legBackRight;
    private final ModelPart legBackLeft;
    private final ModelPart[] spikes = new ModelPart[SPIKE_COUNT];
    private final float[] baseSpikeX = new float[SPIKE_COUNT];
    private final float[] baseSpikeZ = new float[SPIKE_COUNT];

    public ThornCrawlerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.legFrontRight = root.getChild("leg_front_right");
        this.legFrontLeft = root.getChild("leg_front_left");
        this.legBackRight = root.getChild("leg_back_right");
        this.legBackLeft = root.getChild("leg_back_left");

        ModelPart body = root.getChild("body");
        for (int i = 0; i < 8; i++) {
            this.spikes[i] = body.getChild("spike" + i);
        }
        this.spikes[8] = body.getChild("bigspike0");
        this.spikes[9] = body.getChild("bigspike1");
        for (int i = 0; i < SPIKE_COUNT; i++) {
            this.baseSpikeX[i] = this.spikes[i].xRot;
            this.baseSpikeZ[i] = this.spikes[i].zRot;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -6.0F, -8.0F, 12.0F, 8.0F, 16.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        // espinhos pequenos no dorso (2 colunas x 4 fileiras)
        float[] xs = {-3.5F, 3.5F};
        float[] zs = {-5.0F, -1.0F, 3.0F, 6.0F};
        int n = 0;
        for (float x : xs) {
            for (float z : zs) {
                body.addOrReplaceChild("spike" + n,
                        CubeListBuilder.create().texOffs(46, 24).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                        PartPose.offsetAndRotation(x, -6.0F, z, -0.3F, 0.0F, x > 0 ? 0.3F : -0.3F));
                n++;
            }
        }
        // dois espinhos grandes no meio
        body.addOrReplaceChild("bigspike0",
                CubeListBuilder.create().texOffs(24, 40).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, -2.0F, -0.35F, 0.0F, 0.0F));
        body.addOrReplaceChild("bigspike1",
                CubeListBuilder.create().texOffs(24, 40).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, -0.45F, 0.0F, 0.0F));

        // cabeça com presas
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 24).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 7.0F, 6.0F),
                PartPose.offset(0.0F, 15.0F, -8.0F));
        head.addOrReplaceChild("tusk_left",
                CubeListBuilder.create().texOffs(44, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(3.0F, 2.0F, -5.5F));
        head.addOrReplaceChild("tusk_right",
                CubeListBuilder.create().texOffs(44, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(-3.0F, 2.0F, -5.5F));

        // cauda com dois espinhos
        PartDefinition tail = root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 40).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 8.0F),
                PartPose.offset(0.0F, 14.0F, 8.0F));
        tail.addOrReplaceChild("tailspike0",
                CubeListBuilder.create().texOffs(46, 24).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 3.0F, -0.4F, 0.0F, 0.0F));
        tail.addOrReplaceChild("tailspike1",
                CubeListBuilder.create().texOffs(46, 24).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 6.0F, -0.5F, 0.0F, 0.0F));

        // patas
        CubeListBuilder leg = CubeListBuilder.create().texOffs(32, 24).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F);
        root.addOrReplaceChild("leg_front_right", leg, PartPose.offset(-4.5F, 18.0F, -5.0F));
        root.addOrReplaceChild("leg_front_left", leg, PartPose.offset(4.5F, 18.0F, -5.0F));
        root.addOrReplaceChild("leg_back_right", leg, PartPose.offset(-4.5F, 18.0F, 5.0F));
        root.addOrReplaceChild("leg_back_left", leg, PartPose.offset(4.5F, 18.0F, 5.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(ThornCrawlerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);

        float swing = limbSwing * 0.6662F;
        float a = Mth.cos(swing) * 1.1F * limbSwingAmount;
        float b = Mth.cos(swing + (float) Math.PI) * 1.1F * limbSwingAmount;
        this.legFrontRight.xRot = a;
        this.legBackLeft.xRot = a;
        this.legFrontLeft.xRot = b;
        this.legBackRight.xRot = b;

        this.tail.yRot = Mth.cos(ageInTicks * 0.1F) * 0.25F + Mth.cos(swing) * 0.2F * limbSwingAmount;

        // espinhos balançam ao andar e se abrem quando ele vai atirar
        boolean firing = entity.isFiring();
        for (int i = 0; i < SPIKE_COUNT; i++) {
            float rattle = Mth.sin(ageInTicks * 0.9F + i) * 0.04F * limbSwingAmount;
            float flareX = firing ? -0.35F : 0.0F;
            float flareZ = 0.0F;
            if (firing && this.baseSpikeZ[i] != 0.0F) {
                flareZ = this.baseSpikeZ[i] > 0 ? 0.25F : -0.25F;
            }
            this.spikes[i].xRot = this.baseSpikeX[i] + rattle + flareX;
            this.spikes[i].zRot = this.baseSpikeZ[i] + flareZ;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
