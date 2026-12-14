package com.abyssaldread;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AbyssalDread.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.abyssal_dread"))
                    .icon(() -> new ItemStack(ModEntities.LEVIATHAN_EGG.get()))
                    .displayItems((params, out) -> {
                        ModBlocks.ITEMS.getEntries().forEach(i -> out.accept(i.get()));
                        ModEntities.EGGS.getEntries().forEach(i -> out.accept(i.get()));
                    })
                    .build());
}
