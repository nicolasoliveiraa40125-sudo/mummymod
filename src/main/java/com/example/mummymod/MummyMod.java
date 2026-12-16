package com.example.mummymod;

import com.example.mummymod.init.ModEntities;
import com.example.mummymod.init.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MummyMod.MOD_ID)
public class MummyMod {
    public static final String MOD_ID = "mummymod";

    public MummyMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(bus);
        ModItems.ITEMS.register(bus);
        ModItems.TABS.register(bus);
    }
}
