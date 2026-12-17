package com.example.mummymod.entity;

import java.util.EnumSet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;

/** Eriça os espinhos por ~0,7s e dispara 5 espinhos envenenados em leque. */
public class SpikeVolleyGoal extends Goal {
    private final ThornCrawlerEntity crawler;
    private int windup;

    public SpikeVolleyGoal(ThornCrawlerEntity crawler) {
        this.crawler = crawler;
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.crawler.getTarget();
        if (target == null || !target.isAlive() || this.crawler.volleyCooldown > 0) {
            return false;
        }
        double distSqr = this.crawler.distanceToSqr(target);
        return distSqr >= 25.0D && distSqr <= 324.0D && this.crawler.getSensing().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.crawler.getTarget();
        return target != null && target.isAlive() && this.windup > 0;
    }

    @Override
    public void start() {
        this.windup = 14;
        this.crawler.setFiring(true);
        this.crawler.playSound(SoundEvents.WARDEN_AMBIENT, 1.5F, 0.6F);
    }

    @Override
    public void stop() {
        this.crawler.setFiring(false);
    }

    @Override
    public void tick() {
        LivingEntity target = this.crawler.getTarget();
        if (target == null) {
            return;
        }
        this.crawler.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.windup--;
        if (this.windup <= 0) {
            this.fire(target);
        }
    }

    private void fire(LivingEntity target) {
        double dx = target.getX() - this.crawler.getX();
        double dz = target.getZ() - this.crawler.getZ();
        double dy = target.getY(0.5D) - this.crawler.getEyeY();
        dy += Math.sqrt(dx * dx + dz * dz) * 0.12D;

        for (int i = -2; i <= 2; i++) {
            double angle = i * 0.13D;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double rx = dx * cos - dz * sin;
            double rz = dx * sin + dz * cos;

            Arrow spike = new Arrow(this.crawler.level(), this.crawler);
            spike.setBaseDamage(1.0D);
            spike.pickup = AbstractArrow.Pickup.DISALLOWED;
            spike.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            spike.shoot(rx, dy, rz, 1.6F, 1.0F);
            this.crawler.level().addFreshEntity(spike);
        }
        this.crawler.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.2F, 0.8F);
        this.crawler.volleyCooldown = 80 + this.crawler.getRandom().nextInt(40);
    }
}
