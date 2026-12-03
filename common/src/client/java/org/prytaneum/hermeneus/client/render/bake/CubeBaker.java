package org.prytaneum.hermeneus.client.render.bake;

import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.prytaneum.hermeneus.geometry.Bone;
import org.prytaneum.hermeneus.geometry.Cube;

final class CubeBaker {

    private final int textureWidth;
    private final int textureHeight;
    private final QuadWriter out;
    private final Vector3f position = new Vector3f();
    private final Vector3f normal = new Vector3f();

    CubeBaker(int textureWidth, int textureHeight, QuadWriter out) {
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.out = out;
    }

    void bake(Cube cube, Bone bone) {
        Float cubeInflate = cube.inflate();
        Boolean cubeMirror = cube.mirror();
        float inflate = cubeInflate != null ? cubeInflate : bone.inflate();
        boolean mirror = cubeMirror != null ? cubeMirror : bone.mirror();

        Vector3fc origin = cube.origin();
        Vector3fc size = cube.size();
        float[] min = {-(origin.x() + size.x()) - inflate, origin.y() - inflate, origin.z() - inflate};
        float[] max = {-origin.x() + inflate, origin.y() + size.y() + inflate, origin.z() + size.z() + inflate};

        Vector3fc angles = cube.rotation();
        boolean rotated = angles.x() != 0f || angles.y() != 0f || angles.z() != 0f;
        var rotation = new Matrix3f().rotationZYX(
            (float) Math.toRadians(angles.z()), (float) Math.toRadians(-angles.y()), (float) Math.toRadians(-angles.x())
        );
        var pivot = new Vector3f(-cube.pivot().x(), cube.pivot().y(), cube.pivot().z());

        for (FaceLayout face : FaceLayout.values()) {
            UvRect rect = CubeUvs.of(cube, face, mirror);

            if (rect == null || isFlat(face, min, max)) {
                continue;
            }

            normal.set(face.nx, face.ny, face.nz);

            if (rotated) {
                rotation.transform(normal);
            }

            for (int corner = 0; corner < FaceLayout.CORNERS; corner++) {
                int i = corner * FaceLayout.CORNER_INTS;
                int[] c = face.corners;
                position.set(
                    c[i] == 0 ? min[0] : max[0],
                    c[i + 1] == 0 ? min[1] : max[1],
                    c[i + 2] == 0 ? min[2] : max[2]
                );

                if (rotated) {
                    position.sub(pivot);
                    rotation.transform(position);
                    position.add(pivot);
                }

                out.vertex(
                    Units.toBlocks(position.x), Units.toBlocks(position.y), Units.toBlocks(position.z),
                    rect.u(c[i + 3], c[i + 4]) / textureWidth, rect.v(c[i + 3], c[i + 4]) / textureHeight,
                    normal.x, normal.y, normal.z
                );
            }
        }
    }

    private static boolean isFlat(FaceLayout face, float[] min, float[] max) {
        return face.nx == 0 && min[0] == max[0] || face.ny == 0 && min[1] == max[1] || face.nz == 0 && min[2] == max[2];
    }
}
