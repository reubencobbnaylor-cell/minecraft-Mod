package com.abyssaldread;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, AbyssalDread.MODID);
    public static final DeferredRegister<Item> EGGS = DeferredRegister.create(ForgeRegistries.ITEMS, AbyssalDread.MODID);

    public static final RegistryObject<EntityType<LeviathanEntity>> LEVIATHAN = ENTITY_TYPES.register("leviathan",
            () -> EntityType.Builder.of(LeviathanEntity::new, MobCategory.MONSTER)
                    .sized(7.0F, 5.0F).clientTrackingRange(32).updateInterval(2).fireImmune().build("leviathan"));

    public static final RegistryObject<EntityType<SeaSnakeEntity>> SEA_SNAKE = ENTITY_TYPES.register("sea_snake",
            () -> EntityType.Builder.of(SeaSnakeEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.6F).clientTrackingRange(10).build("sea_snake"));

    public static final RegistryObject<EntityType<AnglerEntity>> ANGLER = ENTITY_TYPES.register("abyssal_angler",
            () -> EntityType.Builder.of(AnglerEntity::new, MobCategory.MONSTER)
                    .sized(1.2F, 1.0F).clientTrackingRange(10).build("abyssal_angler"));

    public static final RegistryObject<EntityType<GulperEelEntity>> GULPER = ENTITY_TYPES.register("gulper_eel",
            () -> EntityType.Builder.of(GulperEelEntity::new, MobCategory.MONSTER)
                    .sized(1.6F, 1.2F).clientTrackingRange(12).build("gulper_eel"));

    public static final RegistryObject<EntityType<GhostFishEntity>> GHOST_FISH = ENTITY_TYPES.register("ghost_fish",
            () -> EntityType.Builder.of(GhostFishEntity::new, MobCategory.WATER_AMBIENT)
                    .sized(0.6F, 0.4F).clientTrackingRange(8).build("ghost_fish"));

    public static final RegistryObject<Item> LEVIATHAN_EGG = EGGS.register("leviathan_spawn_egg",
            () -> new ForgeSpawnEggItem(LEVIATHAN, 0x03080d, 0xe8c547, new Item.Properties()));
    public static final RegistryObject<Item> SEA_SNAKE_EGG = EGGS.register("sea_snake_spawn_egg",
            () -> new ForgeSpawnEggItem(SEA_SNAKE, 0x1c2a14, 0xa01818, new Item.Properties()));
    public static final RegistryObject<Item> ANGLER_EGG = EGGS.register("abyssal_angler_spawn_egg",
            () -> new ForgeSpawnEggItem(ANGLER, 0x2b1a10, 0x66fff0, new Item.Properties()));
    public static final RegistryObject<Item> GULPER_EGG = EGGS.register("gulper_eel_spawn_egg",
            () -> new ForgeSpawnEggItem(GULPER, 0x08080c, 0x9b2fd0, new Item.Properties()));
    public static final RegistryObject<Item> GHOST_FISH_EGG = EGGS.register("ghost_fish_spawn_egg",
            () -> new ForgeSpawnEggItem(GHOST_FISH, 0xcfe8f0, 0x6ab0d0, new Item.Properties()));
}
