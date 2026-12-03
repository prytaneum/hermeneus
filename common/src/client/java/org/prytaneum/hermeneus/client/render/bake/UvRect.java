package org.prytaneum.hermeneus.client.render.bake;

/**
 * A texel rectangle from (u, v) spanning (w, h), either of which may be negative to flip that axis. Corner (a, b) is
 * 0 or 1 along each axis; {@code rotation} turns the rectangle clockwise on the face.
 */
record UvRect(float u, float v, float w, float h, int rotation) {

    float u(int a, int b) {
        int along = switch (rotation) {
            case 90 -> b;
            case 180 -> 1 - a;
            case 270 -> 1 - b;
            default -> a;
        };
        return u + w * along;
    }

    float v(int a, int b) {
        int along = switch (rotation) {
            case 90 -> 1 - a;
            case 180 -> 1 - b;
            case 270 -> a;
            default -> b;
        };
        return v + h * along;
    }
}
