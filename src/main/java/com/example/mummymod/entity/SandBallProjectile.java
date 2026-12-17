package com.example.mummymod.entity;

import com.example.mummymod.init.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Bola de areia: causa dano leve + Darkness (e Blindness em mobs). */
public class SandBallProjectile extends ThrowableItemProjectile {

    public SandBallProjectile(EntityType<? extends SandBallProjectile> type, Level level) {
        super(type, level);
    }

    public SandBallProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.SAND_BALL.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SAND;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    /** A areia atravessa múmias e nunca acerta o dono das guardiãs. */
    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        if (target instanceof MummyEntity) {
            return false;
        }
        Entity owner = this.getOwner();
        if (owner instanceof MummyEntity mummy && target.equals(mummy.getOwner())) {
            return false;
        }
        return true;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (target instanceof MummyEntity) {
            return;
        }
        target.hurt(this.damageSources().thrown(this, this.getOwner()), 4.0F);
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0), this.getOwner());
            if (!(living instanceof Player)) {
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), this.getOwner());
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                    this.getX(), this.getY(), this.getZ(), 25, 0.25D, 0.25D, 0.25D, 0.05D);
            this.level().playSound(null, this.blockPosition(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 1.0F, 1.0F);
            this.discard();
        }
    }
}
