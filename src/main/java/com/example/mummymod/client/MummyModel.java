package com.example.mummymod.client;

import com.example.mummymod.entity.MummyEntity;
import net.minecraft.client.model.AbstractZombieModel;
import net.minecraft.client.model.geom.ModelPart;

/** Mesmo esqueleto do zumbi (braços esticados quando agressiva), textura própria. */
public class MummyModel extends AbstractZombieModel<MummyEntity> {
    public MummyModel(ModelPart root) {
        super(root);
    }

    @Override
    public boolean isAggressive(MummyEntity entity) {
        return entity.isAggressive();
    }
}
