package org.prytaneum.hermeneus.geometry;

import java.util.List;

/**
 * Bones have unique names and are ordered parent first; every parent names an earlier bone.
 */
public record Geometry(
    String identifier,
    int textureWidth,
    int textureHeight,
    VisibleBounds bounds,
    List<Bone> bones
) {

    public Geometry {
        bones = List.copyOf(bones);
    }
}
