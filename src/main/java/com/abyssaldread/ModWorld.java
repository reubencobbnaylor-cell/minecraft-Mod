package com.abyssaldread;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModWorld {
    public static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, AbyssalDread.MODID);

    public static final RegistryObject<Codec<AbyssChunkGenerator>> ABYSS =
            CHUNK_GENERATORS.register("abyss", () -> AbyssChunkGenerator.CODEC);

    public static final ResourceKey<Biome> ABYSS_BIOME = ResourceKey.create(Registries.BIOME, AbyssalDread.id("abyss_ocean"));
}
