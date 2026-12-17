package com.example.mummymod.init;

import com.example.mummymod.MummyMod;
import com.example.mummymod.item.BandagedSwordItem;
import com.example.mummymod.item.DesertAmuletItem;
import com.example.mummymod.item.ModArmorMaterials;
import com.example.mummymod.item.ThornArmorItem;
import com.example.mummymod.item.MummyBandageItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MummyMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MummyMod.MOD_ID);

    public static final RegistryObject<Item> MUMMY_BANDAGE = ITEMS.register("mummy_bandage",
            () -> new MummyBandageItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> DESERT_AMULET = ITEMS.register("desert_amulet",
            () -> new DesertAmuletItem(new Item.Properties().durability(64).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> BANDAGED_DIAMOND_SWORD = ITEMS.register("bandaged_diamond_sword",
            () -> new BandagedSwordItem(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> MUMMY_SPAWN_EGG = ITEMS.register("mummy_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MUMMY, 0xD9C79A, 0x6B4F2A, new Item.Properties()));

    public static final RegistryObject<Item> CAVE_THORN = ITEMS.register("cave_thorn",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> THORN_CRAWLER_SPAWN_EGG = ITEMS.register("thorn_crawler_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THORN_CRAWLER, 0x3A3836, 0xE6A040, new Item.Properties()));

    public static final RegistryObject<Item> THORN_HELMET = ITEMS.register("thorn_helmet",
            () -> new ThornArmorItem(ModArmorMaterials.THORN, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> THORN_CHESTPLATE = ITEMS.register("thorn_chestplate",
            () -> new ThornArmorItem(ModArmorMaterials.THORN, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> THORN_LEGGINGS = ITEMS.register("thorn_leggings",
            () -> new ThornArmorItem(ModArmorMaterials.THORN, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> THORN_BOOTS = ITEMS.register("thorn_boots",
            () -> new ThornArmorItem(ModArmorMaterials.THORN, ArmorItem.Type.BOOTS, new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> MUMMY_TAB = TABS.register("mummy_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mummymod"))
                    .icon(() -> new ItemStack(DESERT_AMULET.get()))
                    .displayItems((params, output) -> {
                        output.accept(MUMMY_SPAWN_EGG.get());
                        output.accept(MUMMY_BANDAGE.get());
                        output.accept(DESERT_AMULET.get());
                        output.accept(BANDAGED_DIAMOND_SWORD.get());
                        output.accept(THORN_CRAWLER_SPAWN_EGG.get());
                        output.accept(CAVE_THORN.get());
                        output.accept(THORN_HELMET.get());
                        output.accept(THORN_CHESTPLATE.get());
                        output.accept(THORN_LEGGINGS.get());
                        output.accept(THORN_BOOTS.get());
                    })
                    .build());
}
