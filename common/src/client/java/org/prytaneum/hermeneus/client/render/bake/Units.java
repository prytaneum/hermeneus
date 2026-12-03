package org.prytaneum.hermeneus.client.render.bake;

final class Units {

    private static final float PIXELS_PER_BLOCK = 16f;

    private Units() {
    }

    static float toBlocks(float pixels) {
        return pixels / PIXELS_PER_BLOCK;
    }
}
