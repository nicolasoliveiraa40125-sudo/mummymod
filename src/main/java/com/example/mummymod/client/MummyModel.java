package com.example.mummymod.client;

import com.example.mummymod.entity.MummyEntity;
import net.minecraft.client.model.AbstractZombieModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Esqueleto do zumbi com animações próprias:
 * - andar arrastado (cabeça e corpo balançam);
 * - cabeça "rolando" devagar parada;
 * - ao lançar areia, levanta os dois braços tremendo.
 */
public class MummyModel extends AbstractZombieModel<MummyEntity> {
    public MummyModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(MummyEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        float walk = Mth.cos(limbSwing * 0.6662F);

        // andar arrastado
        this.head.zRot += walk * 0.12F * limbSwingAmount + Mth.sin(ageInTicks * 0.05F) * 0.04F;
        this.body.zRot = walk * 0.07F * limbSwingAmount;
        this.rightLeg.xRot *= 0.8F;
        this.leftLeg.xRot *= 0.8F;

        // lançando areia: braços para cima, tremendo
        if (entity.isCasting()) {
            float shake = Mth.sin(ageInTicks * 1.7F) * 0.08F;
            this.rightArm.xRot = -2.9F + shake;
            this.leftArm.xRot = -2.9F - shake;
            this.rightArm.yRot = 0.0F;
            this.leftArm.yRot = 0.0F;
            this.rightArm.zRot = 0.25F;
            this.leftArm.zRot = -0.25F;
            this.head.xRot -= 0.35F;
        }

        this.hat.copyFrom(this.head);
    }

    @Override
    public boolean isAggressive(MummyEntity entity) {
        return entity.isAggressive();
    }
}
