package com.abyssaldread;

import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AbyssalDread.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.LEVIATHAN.get(), LeviathanEntity.createAttributes().build());
        e.put(ModEntities.SEA_SNAKE.get(), SeaSnakeEntity.createAttributes().build());
        e.put(ModEntities.ANGLER.get(), AnglerEntity.createAttributes().build());
        e.put(ModEntities.GULPER.get(), GulperEelEntity.createAttributes().build());
        e.put(ModEntities.GHOST_FISH.get(), GhostFishEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawns(SpawnPlacementRegisterEvent e) {
        e.register(ModEntities.SEA_SNAKE.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                (type, level, reason, pos, rand) -> AbyssSwimmer.waterSpawn(level, pos, 20, 61),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(ModEntities.ANGLER.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                (type, level, reason, pos, rand) -> AbyssSwimmer.waterSpawn(level, pos, -40, 15),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(ModEntities.GULPER.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                (type, level, reason, pos, rand) -> AbyssSwimmer.waterSpawn(level, pos, -40, -10),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(ModEntities.GHOST_FISH.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                (type, level, reason, pos, rand) -> AbyssSwimmer.waterSpawn(level, pos, -30, 61),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
