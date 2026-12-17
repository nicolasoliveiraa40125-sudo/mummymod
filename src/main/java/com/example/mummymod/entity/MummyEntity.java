package com.example.mummymod.entity;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Múmia do deserto: 30 de vida, joga areia (Darkness), vulnerável a fogo e com fúria.
 * Quando invocada pelo Amuleto do Deserto vira uma "múmia guardiã": protege o dono,
 * não ataca ele e some depois de 2 minutos.
 */
public class MummyEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_CASTING =
            SynchedEntityData.defineId(MummyEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_GUARDIAN =
            SynchedEntityData.defineId(MummyEntity.class, EntityDataSerializers.BOOLEAN);

    /** Ticks até poder jogar areia de novo. */
    public int sandCooldown = 40;
    private boolean enraged = false;
    private UUID ownerUUID;
    private int guardianTicks = 0;

    public MummyEntity(EntityType<? extends MummyEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.21D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CASTING, false);
        this.entityData.define(DATA_GUARDIAN, false);
    }

    // ---------- estado ----------
    public boolean isCasting() {
        return this.entityData.get(DATA_CASTING);
    }

    public void setCasting(boolean casting) {
        this.entityData.set(DATA_CASTING, casting);
    }

    public boolean isGuardian() {
        return this.entityData.get(DATA_GUARDIAN);
    }

    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public LivingEntity getOwner() {
        if (this.ownerUUID == null) {
            return null;
        }
        return this.level().getPlayerByUUID(this.ownerUUID);
    }

    /** Transforma esta múmia em guardiã do jogador. */
    public void setOwner(Player player, int lifetimeTicks) {
        this.ownerUUID = player.getUUID();
        this.guardianTicks = lifetimeTicks;
        this.entityData.set(DATA_GUARDIAN, true);
        this.xpReward = 0;
        this.setPersistenceRequired();
    }

    // ---------- IA ----------
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SandThrowGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(3, new FollowOwnerMummyGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // guardiã: defende o dono e ataca o que o dono ataca
        this.targetSelector.addGoal(1, new OwnerTargetGoal(this, true));
        this.targetSelector.addGoal(2, new OwnerTargetGoal(this, false));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<Mob>(this, Mob.class, 5, true, false,
                entity -> entity instanceof Enemy && !(entity instanceof MummyEntity) && !(entity instanceof Creeper)) {
            @Override
            public boolean canUse() {
                return MummyEntity.this.isGuardian() && super.canUse();
            }
        });

        // múmia selvagem: ataca jogadores e aldeões
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return !MummyEntity.this.isGuardian() && super.canUse();
            }
        });
        this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<AbstractVillager>(this, AbstractVillager.class, false) {
            @Override
            public boolean canUse() {
                return !MummyEntity.this.isGuardian() && super.canUse();
            }
        });
    }

    /** Guardiã nunca ataca o dono nem outras guardiãs. */
    @Override
    public boolean canAttack(LivingEntity target) {
        if (this.isGuardian()) {
            if (this.ownerUUID != null && this.ownerUUID.equals(target.getUUID())) {
                return false;
            }
            if (target instanceof MummyEntity other && other.isGuardian()) {
                return false;
            }
        }
        return super.canAttack(target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.sandCooldown > 0) {
                this.sandCooldown--;
            }
            if (this.isGuardian()) {
                LivingEntity owner = this.getOwner();
                this.guardianTicks--;
                if (this.guardianTicks <= 0 || owner == null || !owner.isAlive()) {
                    this.dissolve();
                }
            }
        } else if (this.random.nextInt(4) == 0) {
            this.level().addParticle(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                    this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, -0.05D, 0.0D);
        }
    }

    /** A guardiã vira poeira quando o tempo acaba. */
    private void dissolve() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                    this.getX(), this.getY(1.0D), this.getZ(), 40, 0.3D, 0.6D, 0.3D, 0.05D);
            this.playSound(SoundEvents.SAND_BREAK, 1.0F, 0.8F);
        }
        this.discard();
    }

    /** Ataque corpo a corpo aplica a "maldição da múmia" (Fraqueza). */
    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
        }
        return hit;
    }

    /** Fogo machuca 50% mais. O dono não consegue ferir as próprias guardiãs. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (this.isGuardian() && attacker != null && attacker.getUUID().equals(this.ownerUUID)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_FIRE)) {
            amount *= 1.5F;
        }
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide && !this.enraged && !this.isGuardian() && this.isAlive()
                && this.getHealth() <= this.getMaxHealth() / 2.0F) {
            this.enraged = true;
            this.sandStorm();
        }
        return result;
    }

    @Override
    protected boolean shouldDropLoot() {
        return !this.isGuardian() && super.shouldDropLoot();
    }

    /** Tempestade de areia: escurece jogadores por perto e dá velocidade à múmia. */
    private void sandStorm() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.playSound(SoundEvents.SAND_BREAK, 2.0F, 0.6F);
        serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                this.getX(), this.getY() + 1.0D, this.getZ(), 200, 3.0D, 1.2D, 3.0D, 0.1D);
        for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10.0D))) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 240, 0), this);
        }
        this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Enraged", this.enraged);
        tag.putBoolean("Guardian", this.isGuardian());
        tag.putInt("GuardianTicks", this.guardianTicks);
        if (this.ownerUUID != null) {
            tag.putUUID("OwnerUUID", this.ownerUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.enraged = tag.getBoolean("Enraged");
        this.guardianTicks = tag.getInt("GuardianTicks");
        if (tag.hasUUID("OwnerUUID")) {
            this.ownerUUID = tag.getUUID("OwnerUUID");
        }
        if (tag.getBoolean("Guardian")) {
            this.entityData.set(DATA_GUARDIAN, true);
            this.xpReward = 0;
            this.setPersistenceRequired();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HUSK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ZOMBIE_STEP, 0.15F, 0.8F);
    }
}
