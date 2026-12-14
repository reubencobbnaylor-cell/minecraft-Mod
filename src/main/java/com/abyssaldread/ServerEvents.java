package com.abyssaldread;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ServerEvents {

    /** New Abyssal Dread worlds start on the beach of the spawn island. */
    @SubscribeEvent
    public void onCreateSpawn(LevelEvent.CreateSpawnPosition event) {
        if (event.getLevel() instanceof ServerLevel level
                && level.getChunkSource().getGenerator() instanceof AbyssChunkGenerator gen) {
            BlockPos pos = gen.findBeachSpawn();
            event.getSettings().setSpawn(pos, 0.0F);
            event.setCanceled(true);
        }
    }

    /** At night, make sure the Leviathan is somewhere out on the water near each player. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }
        if (event.player.tickCount % 200 != 0) {
            return;
        }
        if (!(event.player.level() instanceof ServerLevel level)) {
            return;
        }
        if (!(level.getChunkSource().getGenerator() instanceof AbyssChunkGenerator)) {
            return;
        }
        if (level.isDay() || level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        Player p = event.player;
        if (!level.getEntitiesOfClass(LeviathanEntity.class, p.getBoundingBox().inflate(320.0D)).isEmpty()) {
            return;
        }
        RandomSource r = level.random;
        int sea = level.getSeaLevel();
        for (int attempt = 0; attempt < 16; attempt++) {
            double ang = r.nextDouble() * Math.PI * 2.0D;
            double dist = 90.0D + r.nextInt(50);
            int x = (int) (p.getX() + Math.cos(ang) * dist);
            int z = (int) (p.getZ() + Math.sin(ang) * dist);
            BlockPos base = new BlockPos(x, sea - 4, z);
            if (!level.hasChunkAt(base)) {
                continue;
            }
            boolean open = true;
            for (int dx = -4; dx <= 4 && open; dx += 4) {
                for (int dz = -4; dz <= 4 && open; dz += 4) {
                    BlockPos q = base.offset(dx, 0, dz);
                    open = level.getFluidState(q).is(FluidTags.WATER)
                            && level.getFluidState(q.below(12)).is(FluidTags.WATER);
                }
            }
            if (!open) {
                continue;
            }
            LeviathanEntity leviathan = ModEntities.LEVIATHAN.get().create(level);
            if (leviathan == null) {
                return;
            }
            leviathan.moveTo(x + 0.5D, sea - 4.0D, z + 0.5D, r.nextFloat() * 360.0F, 0.0F);
            leviathan.finalizeSpawn(level, level.getCurrentDifficultyAt(base), MobSpawnType.EVENT, null, null);
            level.addFreshEntity(leviathan);
            p.displayClientMessage(Component.literal("Something enormous stirs beneath the waves...")
                    .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), true);
            return;
        }
    }
}
