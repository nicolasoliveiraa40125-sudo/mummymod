package com.example.mummymod.event;

import com.example.mummymod.MummyMod;
import com.example.mummymod.item.ThornArmorItem;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Armadura espinhosa: cada peça devolve 1 de dano a quem te acerta de perto; o conjunto completo envenena. */
@Mod.EventBusSubscriber(modid = MummyMod.MOD_ID)
public class ThornArmorEvents {

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().is(DamageTypes.THORNS)) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker) || event.getSource().getDirectEntity() != attacker) {
            return;
        }
        LivingEntity victim = event.getEntity();
        int pieces = 0;
        for (ItemStack stack : victim.getArmorSlots()) {
            if (stack.getItem() instanceof ThornArmorItem) {
                pieces++;
            }
        }
        if (pieces == 0) {
            return;
        }
        livingAttacker.hurt(victim.damageSources().thorns(victim), (float) pieces);
        if (pieces == 4) {
            livingAttacker.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), victim);
        }
    }
}
