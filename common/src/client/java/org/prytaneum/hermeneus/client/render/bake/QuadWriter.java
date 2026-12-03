package org.prytaneum.hermeneus.client.render.bake;

import java.util.Arrays;

final class QuadWriter {

    private final float[] data;
    private int size;

    QuadWriter(int quadCapacity) {
        data = new float[quadCapacity * BakedBone.FLOATS_PER_QUAD];
    }

    void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        data[size++] = x;
        data[size++] = y;
        data[size++] = z;
        data[size++] = u;
        data[size++] = v;
        data[size++] = nx;
        data[size++] = ny;
        data[size++] = nz;
    }

    float[] toArray() {
        return Arrays.copyOf(data, size);
    }
}
