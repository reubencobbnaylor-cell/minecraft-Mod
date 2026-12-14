package com.abyssaldread.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Model definitions. All textures are 256x256 with two shared special regions:
 * (0,230) = glowing eyes / lure, (70,230) = teeth.
 */
public class AbyssLayers {

    interface Extras {
        void apply(int i, CubeListBuilder b, float w, float h, float len, int u, int v);
    }

    interface JawMaker {
        void make(PartDefinition head, float w, float h);
    }

    private static LayerDefinition chain(int n, float w0, float h0, float len, float taper, float cy, Extras ex, JawMaker jm) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parent = mesh.getRoot();
        int su = (int) (2 * (len + w0)) + 2;
        int sv = (int) (len + h0) + 2;
        int perRow = Math.max(1, 240 / su);
        float prevLen = 0.0F;
        for (int i = 0; i < n; i++) {
            float k = Math.max(0.2F, 1.0F - taper * i);
            float w = w0 * k;
            float h = h0 * k;
            int u = (i % perRow) * su;
            int v = (i / perRow) * sv;
            CubeListBuilder b = CubeListBuilder.create().texOffs(u, v).addBox(-w / 2.0F, -h / 2.0F, 0.0F, w, h, len);
            ex.apply(i, b, w, h, len, u, v);
            PartDefinition p = parent.addOrReplaceChild("s" + i, b,
                    i == 0 ? PartPose.offset(0.0F, cy, 0.0F) : PartPose.offset(0.0F, 0.0F, prevLen));
            if (i == 0 && jm != null) {
                jm.make(p, w, h);
            }
            parent = p;
            prevLen = len;
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    public static LayerDefinition leviathan() {
        return chain(10, 24.0F, 18.0F, 18.0F, 0.085F, 14.0F, (i, b, w, h, len, u, v) -> {
            float k = w / 24.0F;
            b.texOffs(u, v).addBox(-1.0F, -h / 2.0F - 9.0F * k, 3.0F, 2.0F, 9.0F * k, 8.0F);
            if (i == 2) {
                b.texOffs(u, v).addBox(w / 2.0F, -1.0F, 2.0F, 20.0F, 2.0F, 12.0F);
                b.texOffs(u, v).addBox(-w / 2.0F - 20.0F, -1.0F, 2.0F, 20.0F, 2.0F, 12.0F);
            }
            if (i == 0) {
                b.texOffs(0, 170).addBox(-10.0F, -9.0F, -16.0F, 20.0F, 8.0F, 16.0F);
                b.texOffs(0, 230).addBox(-13.0F, -6.0F, -6.0F, 3.0F, 4.0F, 5.0F);
                b.texOffs(0, 230).addBox(10.0F, -6.0F, -6.0F, 3.0F, 4.0F, 5.0F);
                b.texOffs(0, 230).addBox(-11.0F, -8.0F, -13.0F, 2.0F, 3.0F, 3.0F);
                b.texOffs(0, 230).addBox(9.0F, -8.0F, -13.0F, 2.0F, 3.0F, 3.0F);
                for (int j = 0; j < 6; j++) {
                    b.texOffs(70, 230).addBox(-9.0F + j * 3.5F, -1.0F, -15.0F, 1.5F, 5.0F, 1.5F);
                }
                for (int j = 0; j < 4; j++) {
                    b.texOffs(70, 230).addBox(-10.0F, -1.0F, -12.0F + j * 3.5F, 1.5F, 5.0F, 1.5F);
                    b.texOffs(70, 230).addBox(8.5F, -1.0F, -12.0F + j * 3.5F, 1.5F, 5.0F, 1.5F);
                }
            }
            if (i == 9) {
                b.texOffs(u, v).addBox(-22.0F, -1.0F, len - 6.0F, 44.0F, 2.0F, 16.0F);
            }
        }, (head, w, h) -> {
            CubeListBuilder jaw = CubeListBuilder.create().texOffs(0, 190).addBox(-8.0F, 0.0F, -18.0F, 16.0F, 5.0F, 18.0F);
            for (int j = 0; j < 5; j++) {
                jaw.texOffs(70, 230).addBox(-7.0F + j * 3.5F, -3.0F, -17.0F, 1.5F, 3.0F, 1.5F);
            }
            head.addOrReplaceChild("jaw", jaw, PartPose.offset(0.0F, 4.0F, 0.0F));
        });
    }

    public static LayerDefinition snake() {
        return chain(16, 5.0F, 5.0F, 5.0F, 0.045F, 19.0F, (i, b, w, h, len, u, v) -> {
            if (i == 0) {
                b.texOffs(0, 230).addBox(-3.5F, -2.5F, 1.0F, 1.0F, 2.0F, 2.0F);
                b.texOffs(0, 230).addBox(2.5F, -2.5F, 1.0F, 1.0F, 2.0F, 2.0F);
                b.texOffs(0, 170).addBox(-2.0F, -1.5F, -4.0F, 4.0F, 3.0F, 4.0F);
                b.texOffs(70, 230).addBox(-1.5F, 1.0F, -3.0F, 1.0F, 3.0F, 1.0F);
                b.texOffs(70, 230).addBox(0.5F, 1.0F, -3.0F, 1.0F, 3.0F, 1.0F);
            }
        }, null);
    }

    public static LayerDefinition angler() {
        return chain(3, 14.0F, 13.0F, 10.0F, 0.25F, 16.0F, (i, b, w, h, len, u, v) -> {
            if (i == 0) {
                b.texOffs(0, 170).addBox(-6.0F, -6.5F, -8.0F, 12.0F, 6.0F, 8.0F);
                b.texOffs(0, 230).addBox(-7.5F, -5.0F, -3.0F, 2.0F, 3.0F, 3.0F);
                b.texOffs(0, 230).addBox(5.5F, -5.0F, -3.0F, 2.0F, 3.0F, 3.0F);
                b.texOffs(0, 170).addBox(-0.5F, -14.0F, -6.0F, 1.0F, 8.0F, 1.0F);
                b.texOffs(0, 230).addBox(-1.5F, -17.0F, -8.0F, 3.0F, 3.0F, 3.0F);
                for (int j = 0; j < 5; j++) {
                    b.texOffs(70, 230).addBox(-5.5F + j * 2.6F, -0.5F, -7.5F, 1.0F, 4.0F, 1.0F);
                }
            }
            if (i == 2) {
                b.texOffs(u, v).addBox(-0.5F, -7.0F, len - 2.0F, 1.0F, 14.0F, 6.0F);
            }
        }, (head, w, h) -> {
            CubeListBuilder jaw = CubeListBuilder.create().texOffs(0, 190).addBox(-6.0F, 0.0F, -9.0F, 12.0F, 4.0F, 9.0F);
            for (int j = 0; j < 5; j++) {
                jaw.texOffs(70, 230).addBox(-5.5F + j * 2.6F, -3.0F, -8.5F, 1.0F, 3.0F, 1.0F);
            }
            head.addOrReplaceChild("jaw", jaw, PartPose.offset(0.0F, 2.5F, 0.0F));
        });
    }

    public static LayerDefinition gulper() {
        return chain(8, 10.0F, 9.0F, 9.0F, 0.08F, 18.0F, (i, b, w, h, len, u, v) -> {
            if (i == 0) {
                b.texOffs(0, 170).addBox(-4.5F, -4.5F, -8.0F, 9.0F, 3.0F, 8.0F);
                b.texOffs(0, 230).addBox(-6.0F, -3.0F, 1.0F, 1.5F, 2.0F, 2.0F);
                b.texOffs(0, 230).addBox(4.5F, -3.0F, 1.0F, 1.5F, 2.0F, 2.0F);
            }
        }, (head, w, h) -> {
            CubeListBuilder jaw = CubeListBuilder.create().texOffs(0, 190).addBox(-4.5F, 0.0F, -12.0F, 9.0F, 2.0F, 12.0F);
            jaw.texOffs(0, 190).addBox(-4.0F, 2.0F, -11.0F, 8.0F, 3.0F, 10.0F);
            for (int j = 0; j < 6; j++) {
                jaw.texOffs(70, 230).addBox(-4.0F + j * 1.6F, -2.0F, -11.5F, 0.8F, 2.0F, 0.8F);
            }
            head.addOrReplaceChild("jaw", jaw, PartPose.offset(0.0F, 3.0F, 0.0F));
        });
    }

    public static LayerDefinition ghostFish() {
        return chain(3, 6.0F, 7.0F, 5.0F, 0.15F, 20.0F, (i, b, w, h, len, u, v) -> {
            if (i == 0) {
                b.texOffs(0, 230).addBox(-3.5F, -2.0F, 0.5F, 1.0F, 2.0F, 2.0F);
                b.texOffs(0, 230).addBox(2.5F, -2.0F, 0.5F, 1.0F, 2.0F, 2.0F);
                b.texOffs(u, v).addBox(w / 2.0F, 0.0F, 1.0F, 3.0F, 1.0F, 3.0F);
                b.texOffs(u, v).addBox(-w / 2.0F - 3.0F, 0.0F, 1.0F, 3.0F, 1.0F, 3.0F);
            }
            if (i == 1) {
                b.texOffs(u, v).addBox(-0.5F, -h / 2.0F - 3.0F, 1.0F, 1.0F, 3.0F, 3.0F);
            }
            if (i == 2) {
                b.texOffs(u, v).addBox(-0.5F, -4.0F, len - 1.0F, 1.0F, 8.0F, 4.0F);
            }
        }, null);
    }
}
