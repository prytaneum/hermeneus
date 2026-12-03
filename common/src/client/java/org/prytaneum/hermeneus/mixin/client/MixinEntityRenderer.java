package org.prytaneum.hermeneus.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.prytaneum.hermeneus.client.render.BedrockModelHolder;
import org.prytaneum.hermeneus.client.render.DebugModels;
import org.prytaneum.hermeneus.client.pack.reload.LoadedDefinitions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer<T extends Entity, S extends EntityRenderState> {

    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)"
        + "Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private void hermeneus$attachModel(T entity, float partialTick, CallbackInfoReturnable<S> info) {
        LoadedDefinitions.get()
            .flatMap(definitions -> DebugModels.find(definitions, entity.getType()))
            .ifPresent(model -> ((BedrockModelHolder) info.getReturnValue()).hermeneus$setModel(model));
    }
}
