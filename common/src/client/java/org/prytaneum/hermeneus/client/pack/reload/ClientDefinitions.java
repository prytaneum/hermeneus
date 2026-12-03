package org.prytaneum.hermeneus.client.pack.reload;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.prytaneum.hermeneus.client.render.BedrockModelState;
import org.prytaneum.hermeneus.client.render.BedrockTextures;
import org.prytaneum.hermeneus.client.render.ModelFailures;
import org.prytaneum.hermeneus.client.render.bake.BakedGeometries;
import org.prytaneum.hermeneus.registry.Definitions;

/**
 * Everything the client derives from one definitions snapshot. A reload replaces the whole object, and
 * {@link #close()} must run on the render thread because it releases textures.
 */
public final class ClientDefinitions implements AutoCloseable {

    private final Definitions definitions;
    private final BakedGeometries bakedGeometries;
    private final BedrockTextures textures;
    private final ModelFailures failures = new ModelFailures();
    private final ConcurrentHashMap<ModelKey, Optional<BedrockModelState>> models = new ConcurrentHashMap<>();

    public ClientDefinitions(Definitions definitions) {
        this.definitions = definitions;
        this.bakedGeometries = new BakedGeometries(definitions.geometries());
        this.textures = new BedrockTextures(definitions.stack());
    }

    public ModelFailures failures() {
        return failures;
    }

    public Optional<BedrockModelState> model(String geometry, String texture) {
        return models.computeIfAbsent(new ModelKey(geometry, texture), key -> bakedGeometries.get(geometry)
            .map(baked -> new BedrockModelState(baked, textures.get(texture))));
    }

    @Override
    public void close() {
        textures.close();
        definitions.close();
    }

    private record ModelKey(String geometry, String texture) {
    }
}
