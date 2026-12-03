package org.prytaneum.hermeneus.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.prytaneum.hermeneus.client.pack.reload.LoadedDefinitions;
import org.prytaneum.hermeneus.client.render.BedrockModelHolder;
import org.prytaneum.hermeneus.client.render.BedrockModelState;
import org.prytaneum.hermeneus.client.render.BedrockModelSubmitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public abstract class MixinEntityRenderDispatcher {

    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/"
        + "EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"
        + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
        + "Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    private void hermeneus$submitBedrockModel(
        EntityRenderer<?, ?> renderer,
        EntityRenderState state,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        CameraRenderState camera,
        Operation<Void> original
    ) {
        BedrockModelState model = ((BedrockModelHolder) state).hermeneus$getModel();

        if (model != null) {
            try {
                BedrockModelSubmitter.submit(model, state, poseStack, collector);
            } catch (RuntimeException e) {
                LoadedDefinitions.get().ifPresent(definitions -> definitions.failures().report(state.entityType, e));
                original.call(renderer, state, poseStack, collector, camera);
                return;
            }

            if (state.leashStates != null) {
                for (EntityRenderState.LeashState leash : state.leashStates) {
                    collector.submitLeash(poseStack, leash);
                }
            }

            ((EntityRendererInvoker) renderer).hermeneus$submitNameDisplay(state, poseStack, collector, camera);
        } else {
            original.call(renderer, state, poseStack, collector, camera);
        }
    }
}
