package com.abyssaldread.client;

import com.abyssaldread.AbyssalDread;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class AbyssRenderer<T extends Mob> extends MobRenderer<T, SerpentModel<T>> {
    private final ResourceLocation texture;
    private final float scale;

    public AbyssRenderer(EntityRendererProvider.Context ctx, SerpentModel<T> model, float shadow, String texName, float scale) {
        super(ctx, model, shadow);
        this.texture = new ResourceLocation(AbyssalDread.MODID, "textures/entity/" + texName + ".png");
        this.scale = scale;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(this.scale, this.scale, this.scale);
    }
}
