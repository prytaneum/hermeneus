package org.prytaneum.hermeneus.geometry;

import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record Cube(
    Vector3fc origin,
    Vector3fc size,
    CubeUv uv,
    @Nullable Float inflate,
    @Nullable Boolean mirror,
    Vector3fc rotation,
    Vector3fc pivot
) {
}
