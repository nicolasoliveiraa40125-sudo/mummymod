package com.example.mummymod.client;

import com.example.mummymod.MummyMod;
import com.example.mummymod.entity.ThornCrawlerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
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

/**
 * Colosso de Espinhos: corpo enorme estilo Warden, braços longos com punhos espinhosos,
 * orelhas largas, costelas expostas, coroa de espinhos e espinhos no dorso e nos ombros.
 */
public class ThornCrawlerModel extends EntityModel<ThornCrawlerEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(MummyMod.MOD_ID, "thorn_crawler"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final List<ModelPart> spikeParts = new ArrayList<>();
    private final List<float[]> spikeData = new ArrayList<>(); // {baseX, baseZ, flareX, flareZ}

    public ThornCrawlerModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");

        for (int i = 0; i < 6; i++) {
            this.addSpike(this.body.getChild("dorsal" + i), 0.4F, 0.0F);
        }
        for (int i = 0; i < 2; i++) {
            this.addSpike(this.rightArm.getChild("shoulder" + i), 0.0F, -0.3F);
            this.addSpike(this.leftArm.getChild("shoulder" + i), 0.0F, 0.3F);
        }
        for (int i = 0; i < 7; i++) {
            ModelPart crown = this.head.getChild("crown" + i);
            this.addSpike(crown, -0.1F, Math.signum(crown.zRot) * 0.25F);
        }
    }

    private void addSpike(ModelPart part, float flareX, float flareZ) {
        this.spikeParts.add(part);
        this.spikeData.add(new float[]{part.xRot, part.zRot, flareX, flareZ});
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // ---------- tronco ----------
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -16.0F, -4.5F, 18.0F, 16.0F, 9.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        // espinhos grandes no dorso (2 fileiras x 3)
        CubeListBuilder bigSpike = CubeListBuilder.create().texOffs(0, 48)
                .addBox(-2.0F, -12.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        float[] dorsalX = {-5.5F, 0.0F, 5.5F};
        float[] dorsalY = {-13.0F, -6.0F};
        int n = 0;
        for (float y : dorsalY) {
            for (float x : dorsalX) {
                float tilt = y < -10.0F ? -0.9F : -1.1F;
                body.addOrReplaceChild("dorsal" + n, bigSpike,
                        PartPose.offsetAndRotation(x, y, 4.5F, tilt, 0.0F, 0.0F));
                n++;
            }
        }

        // costelas expostas na frente (deixam frestas onde a luz aparece)
        CubeListBuilder rib = CubeListBuilder.create().texOffs(44, 48)
                .addBox(-6.0F, -1.0F, -2.0F, 12.0F, 2.0F, 2.0F);
        body.addOrReplaceChild("rib0", rib, PartPose.offset(0.0F, -11.0F, -4.5F));
        body.addOrReplaceChild("rib1", rib, PartPose.offset(0.0F, -8.0F, -4.5F));
        body.addOrReplaceChild("rib2", rib, PartPose.offset(0.0F, -5.0F, -4.5F));

        // ---------- cabeça ----------
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 26).addBox(-7.0F, -9.0F, -5.0F, 14.0F, 9.0F, 10.0F),
                PartPose.offset(0.0F, -3.0F, -1.0F));

        // coroa de espinhos
        CubeListBuilder crownSpike = CubeListBuilder.create().texOffs(20, 48)
                .addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F);
        float[][] crown = {
                {-4.0F, -2.0F}, {0.0F, -2.0F}, {4.0F, -2.0F},
                {-5.5F, 2.0F}, {-2.0F, 2.0F}, {2.0F, 2.0F}, {5.5F, 2.0F}};
        for (int i = 0; i < crown.length; i++) {
            head.addOrReplaceChild("crown" + i, crownSpike,
                    PartPose.offsetAndRotation(crown[i][0], -9.0F, crown[i][1], -0.1F, 0.0F, crown[i][0] * 0.07F));
        }

        // orelhas largas (como as do Warden)
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create().texOffs(96, 26).addBox(-1.0F, -5.0F, -4.5F, 1.0F, 10.0F, 9.0F),
                PartPose.offsetAndRotation(-7.0F, -4.5F, 0.0F, 0.0F, 0.0F, -0.2F));
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create().texOffs(96, 26).addBox(0.0F, -5.0F, -4.5F, 1.0F, 10.0F, 9.0F),
                PartPose.offsetAndRotation(7.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.2F));

        // ---------- braços ----------
        CubeListBuilder arm = CubeListBuilder.create().texOffs(80, 0)
                .addBox(-3.5F, 0.0F, -3.5F, 7.0F, 16.0F, 7.0F);
        CubeListBuilder fistBox = CubeListBuilder.create().texOffs(56, 26)
                .addBox(-4.5F, 0.0F, -4.5F, 9.0F, 8.0F, 9.0F);
        CubeListBuilder knuckle = CubeListBuilder.create().texOffs(32, 48)
                .addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F);

        PartDefinition rightArm = root.addOrReplaceChild("right_arm", arm, PartPose.offset(-12.5F, -1.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", arm, PartPose.offset(12.5F, -1.0F, 0.0F));

        PartDefinition rightFist = rightArm.addOrReplaceChild("fist", fistBox, PartPose.offset(0.0F, 16.0F, 0.0F));
        PartDefinition leftFist = leftArm.addOrReplaceChild("fist", fistBox, PartPose.offset(0.0F, 16.0F, 0.0F));
        float[] kx = {-2.5F, 0.0F, 2.5F};
        for (int i = 0; i < kx.length; i++) {
            rightFist.addOrReplaceChild("knuckle" + i, knuckle,
                    PartPose.offsetAndRotation(kx[i], 3.0F, -4.5F, 1.4F, 0.0F, 0.0F));
            leftFist.addOrReplaceChild("knuckle" + i, knuckle,
                    PartPose.offsetAndRotation(kx[i], 3.0F, -4.5F, 1.4F, 0.0F, 0.0F));
        }

        // espinhos de ombro
        for (int i = 0; i < 2; i++) {
            float z = i == 0 ? -2.5F : 2.5F;
            rightArm.addOrReplaceChild("shoulder" + i, bigSpike,
                    PartPose.offsetAndRotation(0.0F, -1.0F, z, 0.0F, 0.0F, -0.45F));
            leftArm.addOrReplaceChild("shoulder" + i, bigSpike,
                    PartPose.offsetAndRotation(0.0F, -1.0F, z, 0.0F, 0.0F, 0.45F));
        }

        // ---------- pernas ----------
        CubeListBuilder leg = CubeListBuilder.create().texOffs(56, 0)
                .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F);
        root.addOrReplaceChild("right_leg", leg, PartPose.offset(-4.5F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", leg, PartPose.offset(4.5F, 12.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(ThornCrawlerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float pi = (float) Math.PI;

        this.head.yRot = netHeadYaw * (pi / 180.0F);
        this.head.xRot = headPitch * (pi / 180.0F);
        this.head.zRot = Mth.sin(ageInTicks * 0.04F) * 0.03F;

        // andar pesado: passos lentos, braços balançando devagar
        float swing = limbSwing * 0.5F;
        float amp = limbSwingAmount;
        this.rightLeg.xRot = Mth.cos(swing) * 1.0F * amp;
        this.leftLeg.xRot = Mth.cos(swing + pi) * 1.0F * amp;
        this.rightArm.xRot = Mth.cos(swing + pi) * 0.7F * amp + Mth.sin(ageInTicks * 0.07F) * 0.03F;
        this.leftArm.xRot = Mth.cos(swing) * 0.7F * amp - Mth.sin(ageInTicks * 0.07F) * 0.03F;
        this.rightArm.zRot = 0.08F + Mth.sin(ageInTicks * 0.05F) * 0.02F;
        this.leftArm.zRot = -0.08F - Mth.sin(ageInTicks * 0.05F) * 0.02F;
        this.body.yRot = Mth.cos(swing) * 0.08F * amp;

        // golpe corpo a corpo: os dois braços descem juntos
        if (this.attackTime > 0.0F) {
            float t = Mth.sin(this.attackTime * pi);
            this.rightArm.xRot -= t * 2.0F;
            this.leftArm.xRot -= t * 2.0F;
            this.head.xRot += t * 0.25F;
        }

        // rugido: braços para cima, tremendo, espinhos se abrem
        boolean firing = entity.isFiring();
        if (firing) {
            float shake = Mth.sin(ageInTicks * 1.5F) * 0.1F;
            this.rightArm.xRot = -2.4F + shake;
            this.leftArm.xRot = -2.4F - shake;
            this.rightArm.zRot = 0.45F;
            this.leftArm.zRot = -0.45F;
            this.head.xRot -= 0.35F;
        }

        for (int i = 0; i < this.spikeParts.size(); i++) {
            float[] d = this.spikeData.get(i);
            float rattle = Mth.sin(ageInTicks * 0.8F + i) * 0.03F * amp;
            this.spikeParts.get(i).xRot = d[0] + rattle + (firing ? d[2] : 0.0F);
            this.spikeParts.get(i).zRot = d[1] + (firing ? d[3] : 0.0F);
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
