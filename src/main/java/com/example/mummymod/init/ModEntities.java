package com.example.mummymod.init;

import com.example.mummymod.MummyMod;
import com.example.mummymod.entity.MummyEntity;
import com.example.mummymod.entity.SandBallProjectile;
import com.example.mummymod.entity.ThornCrawlerEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MummyMod.MOD_ID);

    public static final RegistryObject<EntityType<MummyEntity>> MUMMY = ENTITIES.register("mummy",
            () -> EntityType.Builder.of(MummyEntity::new, MobCategory.MONSTER)
                    .sized(0.66F, 1.98F)
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(MummyMod.MOD_ID, "mummy").toString()));

    public static final RegistryObject<EntityType<ThornCrawlerEntity>> THORN_CRAWLER = ENTITIES.register("thorn_crawler",
            () -> EntityType.Builder.of(ThornCrawlerEntity::new, MobCategory.MONSTER)
                    .sized(1.1F, 2.5F)
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(MummyMod.MOD_ID, "thorn_crawler").toString()));

    public static final RegistryObject<EntityType<SandBallProjectile>> SAND_BALL = ENTITIES.register("sand_ball",
            () -> EntityType.Builder.<SandBallProjectile>of(SandBallProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(new ResourceLocation(MummyMod.MOD_ID, "sand_ball").toString()));
}
