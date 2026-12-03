package org.prytaneum.hermeneus.client.render;

import net.minecraft.resources.Identifier;
import org.prytaneum.hermeneus.client.render.bake.BakedGeometry;

public record BedrockModelState(BakedGeometry geometry, Identifier texture) {
}
