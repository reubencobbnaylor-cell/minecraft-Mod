package com.abyssaldread;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, AbyssalDread.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, AbyssalDread.MODID);

    public static final RegistryObject<Block> ABYSS_FROND = plant("abyss_frond", 7);
    public static final RegistryObject<Block> BLOODWEED = plant("bloodweed", 0);
    public static final RegistryObject<Block> TUBE_ANEMONE = plant("tube_anemone", 11);

    private static RegistryObject<Block> plant(String name, int light) {
        RegistryObject<Block> block = BLOCKS.register(name, () -> new SeagrassBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.PLANT)
                        .replaceable()
                        .noCollission()
                        .instabreak()
                        .sound(SoundType.WET_GRASS)
                        .offsetType(BlockBehaviour.OffsetType.XZ)
                        .pushReaction(PushReaction.DESTROY)
                        .lightLevel(state -> light)));
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
