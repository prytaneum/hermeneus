package org.prytaneum.hermeneus.geometry;

import java.util.Map;

public sealed interface CubeUv {

    record Box(float u, float v) implements CubeUv {
    }

    record PerFace(Map<Face, FaceUv> faces) implements CubeUv {

        public PerFace {
            faces = Map.copyOf(faces);
        }
    }
}
