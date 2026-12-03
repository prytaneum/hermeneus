package org.prytaneum.hermeneus.client.render;

import org.jspecify.annotations.Nullable;

public interface BedrockModelHolder {

    @Nullable BedrockModelState hermeneus$getModel();

    void hermeneus$setModel(@Nullable BedrockModelState model);
}
