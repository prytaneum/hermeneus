package org.prytaneum.hermeneus.client.render.bake;

import java.util.Map;

/**
 * One bone in Java render space, in blocks. {@code quads} holds {@link #FLOATS_PER_VERTEX} floats per vertex
 * (x, y, z, u, v, nx, ny, nz) and {@link #VERTICES_PER_QUAD} vertices per quad. The bone pose is
 * {@code translate(pivot), rotate Z, Y, X by restRotation (radians), scale, translate(-pivot)}. Locators are
 * relative to the pivot. The arrays are shared and must not be modified.
 */
public record BakedBone(
    String name,
    int parent,
    float[] pivot,
    float[] restRotation,
    float[] quads,
    Map<String, BakedLocator> locators
) {

    public static final int FLOATS_PER_VERTEX = 8;
    public static final int VERTICES_PER_QUAD = 4;
    public static final int FLOATS_PER_QUAD = FLOATS_PER_VERTEX * VERTICES_PER_QUAD;

    public BakedBone {
        locators = Map.copyOf(locators);
    }
}
