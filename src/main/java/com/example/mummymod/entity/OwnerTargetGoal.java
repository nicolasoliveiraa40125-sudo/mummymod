package com.example.mummymod.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

/** Guardiã: defende o dono (defend=true) ou ataca o alvo do dono (defend=false). */
public class OwnerTargetGoal extends TargetGoal {
    private final MummyEntity mummy;
    private final boolean defend;
    private LivingEntity candidate;
    private int candidateStamp;
    private int lastStamp;

    public OwnerTargetGoal(MummyEntity mummy, boolean defend) {
        super(mummy, false);
        this.mummy = mummy;
        this.defend = defend;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!this.mummy.isGuardian()) {
            return false;
        }
        LivingEntity owner = this.mummy.getOwner();
        if (owner == null) {
            return false;
        }
        LivingEntity found = this.defend ? owner.getLastHurtByMob() : owner.getLastHurtMob();
        int stamp = this.defend ? owner.getLastHurtByMobTimestamp() : owner.getLastHurtMobTimestamp();
        if (found == null || stamp == this.lastStamp) {
            return false;
        }
        if (!this.canAttack(found, TargetingConditions.DEFAULT)) {
            return false;
        }
        this.candidate = found;
        this.candidateStamp = stamp;
        return true;
    }

    @Override
    public void start() {
        this.mummy.setTarget(this.candidate);
        this.lastStamp = this.candidateStamp;
        super.start();
    }
}
