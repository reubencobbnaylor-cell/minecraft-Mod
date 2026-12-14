package com.abyssaldread.client;

import com.abyssaldread.AbyssalDread;
import com.abyssaldread.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AbyssalDread.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    public static final ModelLayerLocation LEVIATHAN = layer("leviathan");
    public static final ModelLayerLocation SNAKE = layer("sea_snake");
    public static final ModelLayerLocation ANGLER = layer("abyssal_angler");
    public static final ModelLayerLocation GULPER = layer("gulper_eel");
    public static final ModelLayerLocation GHOST = layer("ghost_fish");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(AbyssalDread.id(name), "main");
    }

    private static <T extends Mob> EntityRendererProvider<T> prov(ModelLayerLocation layer, int n, float amp, float speed,
                                                                  float lag, float shadow, String tex, float scale) {
        return ctx -> new AbyssRenderer<T>(ctx, new SerpentModel<T>(ctx.bakeLayer(layer), n, amp, speed, lag), shadow, tex, scale);
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(LEVIATHAN, AbyssLayers::leviathan);
        e.registerLayerDefinition(SNAKE, AbyssLayers::snake);
        e.registerLayerDefinition(ANGLER, AbyssLayers::angler);
        e.registerLayerDefinition(GULPER, AbyssLayers::gulper);
        e.registerLayerDefinition(GHOST, AbyssLayers::ghostFish);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.LEVIATHAN.get(), prov(LEVIATHAN, 10, 0.16F, 0.07F, 0.5F, 0.0F, "leviathan", 4.0F));
        e.registerEntityRenderer(ModEntities.SEA_SNAKE.get(), prov(SNAKE, 16, 0.3F, 0.35F, 0.45F, 0.2F, "sea_snake", 1.0F));
        e.registerEntityRenderer(ModEntities.ANGLER.get(), prov(ANGLER, 3, 0.3F, 0.4F, 0.6F, 0.3F, "abyssal_angler", 1.0F));
        e.registerEntityRenderer(ModEntities.GULPER.get(), prov(GULPER, 8, 0.22F, 0.2F, 0.5F, 0.3F, "gulper_eel", 1.5F));
        e.registerEntityRenderer(ModEntities.GHOST_FISH.get(), prov(GHOST, 3, 0.35F, 0.5F, 0.6F, 0.1F, "ghost_fish", 1.0F));
    }
}
