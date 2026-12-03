package org.prytaneum.hermeneus.client.render.bake;

import org.prytaneum.hermeneus.geometry.Face;

/**
 * A cube face in Java render space. Each corner is {x, y, z, a, b}: x, y and z pick the minimum (0) or maximum (1) of
 * the box, and a and b are the corner's place in the face's UV rectangle, where a runs along the rectangle's first
 * UV axis and b along its second. Corner order matches {@code ModelPart.Cube}.
 */
enum FaceLayout {
    NORTH(Face.NORTH, 0, 0, -1,
        0, 1, 0, 1, 0,
        1, 1, 0, 0, 0,
        1, 0, 0, 0, 1,
        0, 0, 0, 1, 1),
    SOUTH(Face.SOUTH, 0, 0, 1,
        1, 1, 1, 1, 0,
        0, 1, 1, 0, 0,
        0, 0, 1, 0, 1,
        1, 0, 1, 1, 1),
    EAST(Face.EAST, 1, 0, 0,
        1, 1, 0, 1, 0,
        1, 1, 1, 0, 0,
        1, 0, 1, 0, 1,
        1, 0, 0, 1, 1),
    WEST(Face.WEST, -1, 0, 0,
        0, 1, 1, 1, 0,
        0, 1, 0, 0, 0,
        0, 0, 0, 0, 1,
        0, 0, 1, 1, 1),
    UP(Face.UP, 0, 1, 0,
        0, 1, 1, 0, 1,
        1, 1, 1, 1, 1,
        1, 1, 0, 1, 0,
        0, 1, 0, 0, 0),
    DOWN(Face.DOWN, 0, -1, 0,
        0, 0, 0, 0, 1,
        1, 0, 0, 1, 1,
        1, 0, 1, 1, 0,
        0, 0, 1, 0, 0);

    static final int CORNERS = 4;
    static final int CORNER_INTS = 5;

    final Face source;
    final int nx;
    final int ny;
    final int nz;
    final int[] corners;

    FaceLayout(Face source, int nx, int ny, int nz, int... corners) {
        this.source = source;
        this.nx = nx;
        this.ny = ny;
        this.nz = nz;
        this.corners = corners;
    }
}
