package com.example.mummymod.entity;

import java.util.EnumSet;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;

/** A múmia junta areia por ~0,75s e arremessa na direção do alvo. */
public class SandThrowGoal extends Goal {
    private final MummyEntity mummy;
    private int windup;

    public SandThrowGoal(MummyEntity mummy) {
        this.mummy = mummy;
        this.setFlags(EnumSet.noneOf(Goal.Flag.class)); // não bloqueia o andar/atacar
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mummy.getTarget();
        if (target == null || !target.isAlive() || this.mummy.sandCooldown > 0) {
            return false;
        }
        double distSqr = this.mummy.distanceToSqr(target);
        return distSqr >= 16.0D && distSqr <= 400.0D && this.mummy.getSensing().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mummy.getTarget();
        return target != null && target.isAlive() && this.windup > 0;
    }

    @Override
    public void start() {
        this.windup = 15;
        this.mummy.setCasting(true);
        this.mummy.playSound(SoundEvents.SAND_BREAK, 1.0F, 0.7F);
    }

    @Override
    public void stop() {
        this.mummy.setCasting(false);
    }

    @Override
    public void tick() {
        LivingEntity target = this.mummy.getTarget();
        if (target == null) {
            return;
        }
        this.mummy.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.windup--;

        if (this.mummy.level() instanceof ServerLevel serverLevel && this.windup % 3 == 0) {
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                    this.mummy.getX(), this.mummy.getY(1.1D), this.mummy.getZ(), 6, 0.3D, 0.3D, 0.3D, 0.02D);
        }

        if (this.windup <= 0) {
            SandBallProjectile ball = new SandBallProjectile(this.mummy.level(), this.mummy);
            double dx = target.getX() - this.mummy.getX();
            double dz = target.getZ() - this.mummy.getZ();
            double dy = target.getY(0.33D) - ball.getY();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            ball.shoot(dx, dy + horizontal * 0.2D, dz, 1.3F, 6.0F);
            this.mummy.level().addFreshEntity(ball);
            this.mummy.playSound(SoundEvents.SNOWBALL_THROW, 1.0F, 0.5F);
            this.mummy.sandCooldown = 70 + this.mummy.getRandom().nextInt(40);
        }
    }
}
