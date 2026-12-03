package org.prytaneum.hermeneus.client.render.bake;

import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.geometry.Cube;
import org.prytaneum.hermeneus.geometry.CubeUv;
import org.prytaneum.hermeneus.geometry.Face;
import org.prytaneum.hermeneus.geometry.FaceUv;

final class CubeUvs {

    private static final double SIZE_EPSILON = 1e-7;

    private CubeUvs() {
    }

    static @Nullable UvRect of(Cube cube, FaceLayout face, boolean mirror) {
        return switch (cube.uv()) {
            case CubeUv.Box box -> box(box, cube.size(), face, mirror);
            case CubeUv.PerFace perFace -> perFace(perFace, cube.size(), face);
        };
    }

    private static UvRect box(CubeUv.Box box, Vector3fc size, FaceLayout face, boolean mirror) {
        float sx = floored(size.x());
        float sy = floored(size.y());
        float sz = floored(size.z());
        float u = box.u();
        float v = box.v();

        Face net = mirror ? swapEastWest(face.source) : face.source;
        UvRect rect = switch (net) {
            case EAST -> new UvRect(u, v + sz, sz, sy, 0);
            case NORTH -> new UvRect(u + sz, v + sz, sx, sy, 0);
            case WEST -> new UvRect(u + sz + sx, v + sz, sz, sy, 0);
            case SOUTH -> new UvRect(u + 2 * sz + sx, v + sz, sx, sy, 0);
            case UP -> new UvRect(u + sz + sx, v + sz, -sx, -sz, 0);
            case DOWN -> new UvRect(u + sz + 2 * sx, v, -sx, sz, 0);
        };

        return mirror ? new UvRect(rect.u() + rect.w(), rect.v(), -rect.w(), rect.h(), 0) : rect;
    }

    private static @Nullable UvRect perFace(CubeUv.PerFace uv, Vector3fc size, FaceLayout face) {
        FaceUv faceUv = uv.faces().get(face.source);

        if (faceUv == null) {
            return null;
        }

        float w = faceUv.uvSize() != null ? faceUv.uvSize().x() : face.nx != 0 ? size.z() : size.x();
        float h = faceUv.uvSize() != null ? faceUv.uvSize().y() : face.ny != 0 ? size.z() : size.y();

        return new UvRect(faceUv.uv().x(), faceUv.uv().y(), w, h, faceUv.uvRotation());
    }

    private static Face swapEastWest(Face face) {
        return switch (face) {
            case EAST -> Face.WEST;
            case WEST -> Face.EAST;
            default -> face;
        };
    }

    private static float floored(float size) {
        return (float) Math.floor(size + SIZE_EPSILON);
    }
}
