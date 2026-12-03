package org.prytaneum.hermeneus.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.client.render.bake.BakedBone;
import org.prytaneum.hermeneus.client.render.bake.BakedGeometry;

public final class BedrockModelSubmitter {

    private static final int TRANSLUCENT_COLOR = 654311423;

    private static PoseStack.Pose[] bonePoses = new PoseStack.Pose[0];

    private BedrockModelSubmitter() {
    }

    public static void submit(
        BedrockModelState model,
        EntityRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector collector
    ) {
        boolean invisibleToPlayer = state instanceof LivingEntityRenderState living && living.isInvisibleToPlayer;
        boolean translucent = state.isInvisible && !invisibleToPlayer;
        RenderType renderType = null;

        if (translucent) {
            renderType = RenderTypes.entityTranslucentCull(model.texture());
        } else if (!state.isInvisible) {
            renderType = RenderTypes.entityCutout(model.texture());
        }

        int color = translucent ? TRANSLUCENT_COLOR : -1;
        BakedGeometry geometry = model.geometry();
        BakedBone[] bones = geometry.bones();
        ensureCapacity(bones.length);

        poseStack.pushPose();

        try {
            if (state instanceof LivingEntityRenderState living) {
                poseStack.rotateDegrees(Axis.YP, 180f - living.bodyRot);
                poseStack.scale(living.scale, living.scale, living.scale);
            }

            for (int index = 0; index < bones.length; index++) {
                BakedBone bone = bones[index];
                PoseStack.Pose pose = bonePoses[index];
                pose.set(bone.parent() < 0 ? poseStack.last() : bonePoses[bone.parent()]);
                applyBone(bone, pose);
                submitBone(bone, pose, state.lightCoords, color, renderType, poseStack, collector);
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void ensureCapacity(int size) {
        if (bonePoses.length >= size) {
            return;
        }

        PoseStack.Pose[] grown = new PoseStack.Pose[size];
        System.arraycopy(bonePoses, 0, grown, 0, bonePoses.length);

        for (int i = bonePoses.length; i < size; i++) {
            grown[i] = new PoseStack.Pose();
        }

        bonePoses = grown;
    }

    private static void submitBone(
        BakedBone bone,
        PoseStack.Pose pose,
        int light,
        int color,
        @Nullable RenderType renderType,
        PoseStack poseStack,
        SubmitNodeCollector collector
    ) {
        poseStack.pushPose();

        try {
            poseStack.last().set(pose);

            if (renderType != null && bone.quads().length > 0) {
                collector.submitCustomGeometry(
                    poseStack, renderType, (p, consumer) -> write(bone.quads(), light, color, p, consumer)
                );
            }

            if (Constants.DEBUG) {
                collector.order(BoneOverlay.ORDER_AFTER_MODELS).submitCustomGeometry(
                    poseStack, RenderTypes.lines(), (p, consumer) -> BoneOverlay.write(bone, p, consumer)
                );
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void applyBone(BakedBone bone, PoseStack.Pose pose) {
        float[] pivot = bone.pivot();
        float[] rotation = bone.restRotation();
        pose.translate(pivot[0], pivot[1], pivot[2]);
        pose.pose().rotateZYX(rotation[2], rotation[1], rotation[0]);
        pose.normal().rotateZYX(rotation[2], rotation[1], rotation[0]);
        pose.translate(-pivot[0], -pivot[1], -pivot[2]);
    }

    private static void write(float[] quads, int light, int color, PoseStack.Pose pose, VertexConsumer consumer) {
        for (int i = 0; i < quads.length; i += BakedBone.FLOATS_PER_VERTEX) {
            consumer.addVertex(pose, quads[i], quads[i + 1], quads[i + 2])
                .setColor(color)
                .setUv(quads[i + 3], quads[i + 4])
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, quads[i + 5], quads[i + 6], quads[i + 7]);
        }
    }
}
