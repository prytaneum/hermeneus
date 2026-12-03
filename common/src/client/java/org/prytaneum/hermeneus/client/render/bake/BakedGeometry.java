package org.prytaneum.hermeneus.client.render.bake;

import java.util.Map;

/**
 * Bones ordered parent first; {@link BakedBone#parent()} is an index into {@code bones}, or -1 for a root.
 */
public record BakedGeometry(String identifier, BakedBone[] bones, Map<String, Integer> boneIndex) {

    public BakedGeometry {
        boneIndex = Map.copyOf(boneIndex);
    }
}
