package org.prytaneum.hermeneus.molang.math;

import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;

import org.jspecify.annotations.Nullable;

public final class Easing {

    private static final String PREFIX = "math.ease_";
    private static final double BACK = 1.70158;
    private static final double BACK_IN_OUT = BACK * 1.525;
    private static final double ELASTIC = 2 * Math.PI / 3;
    private static final double ELASTIC_IN_OUT = 2 * Math.PI / 4.5;

    private static final Map<String, DoubleUnaryOperator> CURVES = curves();

    private Easing() {
    }

    public static @Nullable DoubleUnaryOperator find(String name) {
        return CURVES.get(name);
    }

    private static Map<String, DoubleUnaryOperator> curves() {
        var ins = Map.<String, DoubleUnaryOperator>of(
            "quad", t -> t * t,
            "cubic", t -> t * t * t,
            "quart", t -> t * t * t * t,
            "quint", t -> t * t * t * t * t,
            "sine", t -> 1 - Math.cos(t * Math.PI / 2),
            "expo", t -> t == 0 ? 0 : Math.pow(2, 10 * t - 10),
            "circ", t -> 1 - Math.sqrt(1 - t * t),
            "back", t -> (BACK + 1) * t * t * t - BACK * t * t,
            "elastic", t -> t == 0 || t == 1 ? t : -Math.pow(2, 10 * t - 10) * Math.sin((10 * t - 10.75) * ELASTIC),
            "bounce", t -> 1 - bounceOut(1 - t)
        );
        var curves = new HashMap<String, DoubleUnaryOperator>();

        ins.forEach((kind, in) -> {
            curves.put(PREFIX + "in_" + kind, in);
            curves.put(PREFIX + "out_" + kind, t -> 1 - in.applyAsDouble(1 - t));
            curves.put(PREFIX + "in_out_" + kind, t -> t < 0.5
                ? in.applyAsDouble(2 * t) / 2
                : 1 - in.applyAsDouble(2 - 2 * t) / 2);
        });

        curves.put(PREFIX + "out_bounce", Easing::bounceOut);
        curves.put(PREFIX + "in_out_back", Easing::backInOut);
        curves.put(PREFIX + "in_out_elastic", Easing::elasticInOut);

        return Map.copyOf(curves);
    }

    private static double bounceOut(double t) {
        double n = 7.5625;
        double d = 2.75;

        if (t < 1 / d) {
            return n * t * t;
        }

        if (t < 2 / d) {
            t -= 1.5 / d;
            return n * t * t + 0.75;
        }

        if (t < 2.5 / d) {
            t -= 2.25 / d;
            return n * t * t + 0.9375;
        }

        t -= 2.625 / d;
        return n * t * t + 0.984375;
    }

    private static double backInOut(double t) {
        return t < 0.5
            ? Math.pow(2 * t, 2) * ((BACK_IN_OUT + 1) * 2 * t - BACK_IN_OUT) / 2
            : (Math.pow(2 * t - 2, 2) * ((BACK_IN_OUT + 1) * (t * 2 - 2) + BACK_IN_OUT) + 2) / 2;
    }

    private static double elasticInOut(double t) {
        if (t == 0 || t == 1) {
            return t;
        }

        double wave = Math.sin((20 * t - 11.125) * ELASTIC_IN_OUT);

        return t < 0.5
            ? -(Math.pow(2, 20 * t - 10) * wave) / 2
            : Math.pow(2, -20 * t + 10) * wave / 2 + 1;
    }
}
