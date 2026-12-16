package com.example.mummymod.item;

import com.example.mummymod.entity.MummyEntity;
import com.example.mummymod.entity.SandBallProjectile;
import com.example.mummymod.init.ModEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * Amuleto do Deserto.
 * Clique direito: arremessa areia (Darkness).
 * Agachado + clique direito: invoca 4 múmias guardiãs por 2 minutos.
 */
public class DesertAmuletItem extends Item {
    private static final int GUARDIAN_COUNT = 4;
    private static final int GUARDIAN_LIFETIME = 2400; // 2 minutos

    public DesertAmuletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            return this.summonGuardians(level, player, hand, stack);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
        if (!level.isClientSide) {
            SandBallProjectile ball = new SandBallProjectile(level, player);
            ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.6F, 1.0F);
            level.addFreshEntity(ball);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        player.getCooldowns().addCooldown(this, 30);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private InteractionResultHolder<ItemStack> summonGuardians(Level level, Player player, InteractionHand hand, ItemStack stack) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.success(stack);
        }

        List<MummyEntity> existing = serverLevel.getEntitiesOfClass(MummyEntity.class,
                player.getBoundingBox().inflate(64.0D),
                m -> m.isGuardian() && player.getUUID().equals(m.getOwnerUUID()));
        if (existing.size() >= GUARDIAN_COUNT) {
            player.displayClientMessage(Component.translatable("message.mummymod.guardians_active"), true);
            return InteractionResultHolder.fail(stack);
        }

        for (int i = 0; i < GUARDIAN_COUNT; i++) {
            double angle = Math.toRadians(i * 90.0D + 45.0D);
            double x = player.getX() + Math.cos(angle) * 2.0D;
            double z = player.getZ() + Math.sin(angle) * 2.0D;

            MummyEntity mummy = ModEntities.MUMMY.get().create(serverLevel);
            if (mummy == null) {
                continue;
            }
            mummy.moveTo(x, player.getY(), z, player.getYRot(), 0.0F);
            if (!serverLevel.noCollision(mummy)) {
                mummy.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
            }
            mummy.setOwner(player, GUARDIAN_LIFETIME);
            serverLevel.addFreshEntity(mummy);
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                    x, player.getY() + 1.0D, z, 25, 0.3D, 0.6D, 0.3D, 0.05D);
        }

        serverLevel.playSound(null, player.blockPosition(),
                SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.0F, 1.0F);
        stack.hurtAndBreak(8, player, p -> p.broadcastBreakEvent(hand));
        player.getCooldowns().addCooldown(this, 200);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.mummymod.desert_amulet.throw").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.mummymod.desert_amulet.summon").withStyle(ChatFormatting.GOLD));
    }
}
