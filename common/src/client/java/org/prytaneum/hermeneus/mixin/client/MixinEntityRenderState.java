package org.prytaneum.hermeneus.mixin.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.client.render.BedrockModelHolder;
import org.prytaneum.hermeneus.client.render.BedrockModelState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class MixinEntityRenderState implements BedrockModelHolder {

    @Unique
    private @Nullable BedrockModelState hermeneus$model;

    @Override
    public @Nullable BedrockModelState hermeneus$getModel() {
        return hermeneus$model;
    }

    @Override
    public void hermeneus$setModel(@Nullable BedrockModelState model) {
        hermeneus$model = model;
    }
}
