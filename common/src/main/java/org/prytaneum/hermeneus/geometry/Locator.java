package org.prytaneum.hermeneus.geometry;

import org.joml.Vector3fc;

public record Locator(Vector3fc offset, Vector3fc rotation, boolean ignoreInheritedScale) {
}
