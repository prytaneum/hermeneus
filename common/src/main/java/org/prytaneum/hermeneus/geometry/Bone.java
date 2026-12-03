package org.prytaneum.hermeneus.geometry;

import java.util.List;
import java.util.Map;

import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record Bone(
    String name,
    @Nullable String parent,
    Vector3fc pivot,
    Vector3fc rotation,
    @Nullable Vector3fc bindPoseRotation,
    boolean mirror,
    float inflate,
    boolean neverRender,
    List<Cube> cubes,
    Map<String, Locator> locators,
    @Nullable String binding,
    @Nullable PolyMesh polyMesh,
    List<TextureMesh> textureMeshes
) {

    public Bone {
        cubes = List.copyOf(cubes);
        locators = Map.copyOf(locators);
        textureMeshes = List.copyOf(textureMeshes);
    }

    public Bone withParent(@Nullable String newParent) {
        return new Bone(name, newParent, pivot, rotation, bindPoseRotation, mirror, inflate, neverRender,
            cubes, locators, binding, polyMesh, textureMeshes);
    }
}
