package org.prytaneum.hermeneus.geometry;

import org.joml.Vector3fc;

public record TextureMesh(
    String texture,
    Vector3fc position,
    Vector3fc localPivot,
    Vector3fc rotation,
    Vector3fc scale,
    boolean usePixelDepth
) {
}
