package com.abyssaldread;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AbyssalDread.MODID)
public class AbyssalDread {
    public static final String MODID = "abyssal_dread";

    public AbyssalDread() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModBlocks.ITEMS.register(bus);
        ModEntities.ENTITY_TYPES.register(bus);
        ModEntities.EGGS.register(bus);
        ModWorld.CHUNK_GENERATORS.register(bus);
        ModTabs.TABS.register(bus);
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
