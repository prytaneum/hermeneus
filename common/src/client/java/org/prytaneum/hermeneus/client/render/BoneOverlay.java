package org.prytaneum.hermeneus.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.prytaneum.hermeneus.client.render.bake.BakedBone;
import org.prytaneum.hermeneus.client.render.bake.BakedLocator;

public final class BoneOverlay {

    private static final float PIVOT_AXIS_LENGTH = 3f / 16f;
    private static final float LOCATOR_HALF_LENGTH = 0.03f;
    private static final float LINE_WIDTH = 2f;
    private static final int RED = 0xFFFF3030;
    private static final int GREEN = 0xFF30FF30;
    private static final int BLUE = 0xFF3060FF;
    private static final int YELLOW = 0xFFFFFF30;

    public static final int ORDER_AFTER_MODELS = 100;

    private BoneOverlay() {
    }

    public static void write(BakedBone bone, PoseStack.Pose pose, VertexConsumer consumer) {
        float[] pivot = bone.pivot();
        float x = pivot[0];
        float y = pivot[1];
        float z = pivot[2];

        line(consumer, pose, x, y, z, 1f, 0f, 0f, PIVOT_AXIS_LENGTH, RED);
        line(consumer, pose, x, y, z, 0f, 1f, 0f, PIVOT_AXIS_LENGTH, GREEN);
        line(consumer, pose, x, y, z, 0f, 0f, 1f, PIVOT_AXIS_LENGTH, BLUE);

        for (BakedLocator locator : bone.locators().values()) {
            cross(consumer, pose, x + locator.x(), y + locator.y(), z + locator.z());
        }
    }

    private static void cross(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z) {
        float length = 2 * LOCATOR_HALF_LENGTH;
        line(consumer, pose, x - LOCATOR_HALF_LENGTH, y, z, 1f, 0f, 0f, length, YELLOW);
        line(consumer, pose, x, y - LOCATOR_HALF_LENGTH, z, 0f, 1f, 0f, length, YELLOW);
        line(consumer, pose, x, y, z - LOCATOR_HALF_LENGTH, 0f, 0f, 1f, length, YELLOW);
    }

    private static void line(
        VertexConsumer consumer, PoseStack.Pose pose,
        float x, float y, float z, float nx, float ny, float nz, float length, int color
    ) {
        consumer.addVertex(pose, x, y, z).setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(LINE_WIDTH);
        consumer.addVertex(pose, x + nx * length, y + ny * length, z + nz * length)
            .setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(LINE_WIDTH);
    }
}
