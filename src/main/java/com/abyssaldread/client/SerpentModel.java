package com.abyssaldread.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** A chain of body segments that undulates. Segment i is parented to segment i-1. */
public class SerpentModel<T extends Entity> extends EntityModel<T> {
    private final ModelPart root;
    private final ModelPart[] segs;
    private final ModelPart jaw;
    private final float amp;
    private final float speed;
    private final float lag;

    public SerpentModel(ModelPart root, int n, float amp, float speed, float lag) {
        this.root = root;
        this.amp = amp;
        this.speed = speed;
        this.lag = lag;
        this.segs = new ModelPart[n];
        ModelPart cur = root;
        for (int i = 0; i < n; i++) {
            cur = cur.getChild("s" + i);
            this.segs[i] = cur;
        }
        this.jaw = this.segs[0].hasChild("jaw") ? this.segs[0].getChild("jaw") : null;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float t = ageInTicks * this.speed;
        float power = 0.6F + Math.min(limbSwingAmount, 1.0F) * 0.8F;
        int n = this.segs.length;
        for (int i = 0; i < n; i++) {
            float k = 0.35F + 0.65F * i / Math.max(1, n - 1);
            this.segs[i].yRot = Mth.sin(t - i * this.lag) * this.amp * k * power;
            this.segs[i].xRot = Mth.cos(t * 0.5F - i * this.lag) * this.amp * 0.25F * k;
        }
        this.segs[0].yRot += netHeadYaw * ((float) Math.PI / 180F) * 0.4F;
        this.segs[0].xRot += headPitch * ((float) Math.PI / 180F) * 0.6F;
        if (this.jaw != null) {
            this.jaw.xRot = 0.12F + (Mth.sin(ageInTicks * 0.07F) + 1.0F) * 0.12F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
