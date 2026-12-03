package org.prytaneum.hermeneus.geometry;

import java.util.Arrays;
import java.util.Optional;

public enum Face {
    NORTH,
    SOUTH,
    EAST,
    WEST,
    UP,
    DOWN;

    public static Optional<Face> byName(String name) {
        return Arrays.stream(values()).filter(face -> face.name().equalsIgnoreCase(name)).findFirst();
    }
}
