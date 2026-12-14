package com.abyssaldread.client;

import com.abyssaldread.AbyssalDread;
import com.abyssaldread.ModWorld;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Underwater fog that closes in the deeper you go, so the bottom is never visible. */
@Mod.EventBusSubscriber(modid = AbyssalDread.MODID, value = Dist.CLIENT)
public class ClientForgeEvents {

    private static boolean inAbyss(Camera cam) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.getBiome(BlockPos.containing(cam.getPosition())).is(ModWorld.ABYSS_BIOME);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog e) {
        Camera cam = e.getCamera();
        if (cam.getFluidInCamera() != FogType.WATER || !inAbyss(cam)) {
            return;
        }
        double y = cam.getPosition().y;
        float far = (float) Mth.clamp(4.0D + (y + 40.0D) * 0.2D, 3.5D, 22.0D);
        e.setNearPlaneDistance(-8.0F);
        e.setFarPlaneDistance(far);
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor e) {
        Camera cam = e.getCamera();
        if (cam.getFluidInCamera() != FogType.WATER || !inAbyss(cam)) {
            return;
        }
        float f = (float) Mth.clamp((cam.getPosition().y + 40.0D) / 110.0D, 0.02D, 1.0D);
        f = f * f;
        e.setRed(e.getRed() * f);
        e.setGreen(e.getGreen() * f);
        e.setBlue(e.getBlue() * f);
    }
}
