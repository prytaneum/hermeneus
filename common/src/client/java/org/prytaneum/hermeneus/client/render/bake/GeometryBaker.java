package org.prytaneum.hermeneus.client.render.bake;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Vector3fc;
import org.prytaneum.hermeneus.geometry.Bone;
import org.prytaneum.hermeneus.geometry.Cube;
import org.prytaneum.hermeneus.geometry.Geometry;
import org.prytaneum.hermeneus.geometry.Locator;
import org.prytaneum.hermeneus.geometry.PolyMesh;

final class GeometryBaker {

    private static final float[] NO_QUADS = new float[0];

    private GeometryBaker() {
    }

    static BakedGeometry bake(Geometry geometry) {
        List<Bone> bones = geometry.bones();
        var baked = new BakedBone[bones.size()];
        var boneIndex = new HashMap<String, Integer>();

        for (int i = 0; i < baked.length; i++) {
            Bone bone = bones.get(i);
            int parent = bone.parent() == null ? -1 : boneIndex.get(bone.parent());
            baked[i] = bakeBone(bone, parent, geometry);
            boneIndex.put(bone.name(), i);
        }

        return new BakedGeometry(geometry.identifier(), baked, boneIndex);
    }

    private static BakedBone bakeBone(Bone bone, int parent, Geometry geometry) {
        Vector3fc pivot = bone.pivot();
        Vector3fc rest = bone.bindPoseRotation() != null ? bone.bindPoseRotation() : bone.rotation();

        return new BakedBone(
            bone.name(),
            parent,
            new float[]{Units.toBlocks(-pivot.x()), Units.toBlocks(pivot.y()), Units.toBlocks(pivot.z())},
            new float[]{
                (float) Math.toRadians(-rest.x()), (float) Math.toRadians(-rest.y()), (float) Math.toRadians(rest.z())
            },
            bone.neverRender() ? NO_QUADS : quads(bone, geometry),
            locators(bone)
        );
    }

    private static float[] quads(Bone bone, Geometry geometry) {
        PolyMesh mesh = bone.polyMesh();
        int capacity = bone.cubes().size() * FaceLayout.values().length + (mesh == null ? 0 : mesh.polygons().size());

        if (capacity == 0) {
            return NO_QUADS;
        }

        var out = new QuadWriter(capacity);
        var cubes = new CubeBaker(geometry.textureWidth(), geometry.textureHeight(), out);

        for (Cube cube : bone.cubes()) {
            cubes.bake(cube, bone);
        }

        if (mesh != null) {
            PolyMeshBaker.bake(mesh, geometry.textureWidth(), geometry.textureHeight(), out);
        }

        return out.toArray();
    }

    private static Map<String, BakedLocator> locators(Bone bone) {
        var result = new HashMap<String, BakedLocator>();
        Vector3fc pivot = bone.pivot();

        for (Map.Entry<String, Locator> entry : bone.locators().entrySet()) {
            Vector3fc offset = entry.getValue().offset();
            result.put(entry.getKey(), new BakedLocator(
                Units.toBlocks(pivot.x() - offset.x()),
                Units.toBlocks(offset.y() - pivot.y()),
                Units.toBlocks(offset.z() - pivot.z())
            ));
        }

        return result;
    }
}
