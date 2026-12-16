package com.example.mummymod.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;

/** Guardiã segue o dono e teletransporta se ficar muito longe. */
public class FollowOwnerMummyGoal extends Goal {
    private final MummyEntity mummy;
    private LivingEntity owner;
    private int recalc;

    public FollowOwnerMummyGoal(MummyEntity mummy) {
        this.mummy = mummy;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.mummy.isGuardian() || this.mummy.getTarget() != null) {
            return false;
        }
        this.owner = this.mummy.getOwner();
        return this.owner != null && this.mummy.distanceToSqr(this.owner) > 25.0D;
    }

    @Override
    public boolean canContinueToUse() {
        return this.owner != null && this.owner.isAlive() && this.mummy.getTarget() == null
                && this.mummy.distanceToSqr(this.owner) > 9.0D;
    }

    @Override
    public void start() {
        this.recalc = 0;
    }

    @Override
    public void stop() {
        this.mummy.getNavigation().stop();
        this.owner = null;
    }

    @Override
    public void tick() {
        if (this.owner == null) {
            return;
        }
        this.mummy.getLookControl().setLookAt(this.owner, 10.0F, (float) this.mummy.getMaxHeadXRot());
        if (--this.recalc <= 0) {
            this.recalc = 10;
            if (this.mummy.distanceToSqr(this.owner) >= 400.0D) {
                this.teleportToOwner();
            } else {
                this.mummy.getNavigation().moveTo(this.owner, 1.2D);
            }
        }
    }

    private void teleportToOwner() {
        for (int i = 0; i < 10; i++) {
            double x = this.owner.getX() + (this.mummy.getRandom().nextDouble() - 0.5D) * 6.0D;
            double z = this.owner.getZ() + (this.mummy.getRandom().nextDouble() - 0.5D) * 6.0D;
            double y = this.owner.getY();
            AABB moved = this.mummy.getBoundingBox().move(x - this.mummy.getX(), y - this.mummy.getY(), z - this.mummy.getZ());
            if (this.mummy.level().noCollision(this.mummy, moved)) {
                this.mummy.moveTo(x, y, z, this.mummy.getYRot(), this.mummy.getXRot());
                this.mummy.getNavigation().stop();
                return;
            }
        }
    }
}
