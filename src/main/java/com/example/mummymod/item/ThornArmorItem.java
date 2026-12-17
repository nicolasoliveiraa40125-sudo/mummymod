package com.example.mummymod.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Peça da armadura espinhosa (o efeito de espinhos está em ThornArmorEvents). */
public class ThornArmorItem extends ArmorItem {
    public ThornArmorItem(ArmorMaterial material, ArmorItem.Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.mummymod.thorn_armor").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.mummymod.thorn_armor_set").withStyle(ChatFormatting.GOLD));
    }
}
