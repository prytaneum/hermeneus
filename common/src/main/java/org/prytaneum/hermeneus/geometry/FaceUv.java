package org.prytaneum.hermeneus.geometry;

import org.joml.Vector2fc;
import org.jspecify.annotations.Nullable;

public record FaceUv(
    Vector2fc uv,
    @Nullable Vector2fc uvSize,
    @Nullable String materialInstance,
    int uvRotation
) {
}
