package org.prytaneum.hermeneus.molang.math;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.DoubleUnaryOperator;
import java.util.random.RandomGenerator;

import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.molang.runtime.Bindings;
import org.prytaneum.hermeneus.molang.runtime.Value;

public final class MathFunctions implements Bindings {

    private static final String PREFIX = "math.";
    private static final String EASE_PREFIX = "ease_";
    private static final int MAX_DICE = 1024;

    private final RandomGenerator random;
    private final Set<String> unknown = ConcurrentHashMap.newKeySet();

    public MathFunctions(RandomGenerator random) {
        this.random = random;
    }

    @Override
    public @Nullable Value resolve(String name, List<Value> arguments) {
        if (!name.startsWith(PREFIX)) {
            return null;
        }

        String function = name.substring(PREFIX.length());
        double a = argument(arguments, 0);
        double b = argument(arguments, 1);
        double c = argument(arguments, 2);
        Double result = function.startsWith(EASE_PREFIX) ? ease(function.substring(EASE_PREFIX.length()), a, b, c)
            : evaluate(function, a, b, c);

        if (result == null) {
            if (unknown.add(name)) {
                Constants.LOG.warn("Unknown Molang function {}", name);
            }

            return null;
        }

        return Value.of(result);
    }

    private @Nullable Double evaluate(String function, double a, double b, double c) {
        return switch (function) {
            case "pi" -> Math.PI;
            case "abs" -> Math.abs(a);
            case "ceil" -> Math.ceil(a);
            case "floor" -> Math.floor(a);
            case "sqrt" -> Math.sqrt(a);
            case "exp" -> Math.exp(a);
            case "ln" -> Math.log(a);
            case "pow" -> Math.pow(a, b);
            case "round" -> (double) Math.round(a);
            case "trunc" -> a < 0 ? Math.ceil(a) : Math.floor(a);
            case "sin" -> Math.sin(Math.toRadians(a));
            case "cos" -> Math.cos(Math.toRadians(a));
            case "asin" -> Math.toDegrees(Math.asin(a));
            case "acos" -> Math.toDegrees(Math.acos(a));
            case "atan" -> Math.toDegrees(Math.atan(a));
            case "atan2" -> Math.toDegrees(Math.atan2(a, b));
            case "min" -> Math.min(a, b);
            case "max" -> Math.max(a, b);
            case "clamp" -> Math.min(Math.max(a, b), c);
            case "mod" -> b == 0 ? 0 : a % b;
            case "sign" -> a > 0 ? 1.0 : -1.0;
            case "copy_sign" -> Math.copySign(a, b);
            case "lerp" -> a + (b - a) * c;
            case "inverse_lerp" -> a == b ? 0 : (c - a) / (b - a);
            case "min_angle" -> minAngle(a);
            case "lerprotate" -> a + minAngle(b - a) * c;
            case "hermite_blend" -> 3 * a * a - 2 * a * a * a;
            case "random" -> random(a, b);
            case "random_integer" -> randomInteger(a, b);
            case "die_roll" -> dice(a, b, c, false);
            case "die_roll_integer" -> dice(a, b, c, true);
            default -> null;
        };
    }

    private static @Nullable Double ease(String curve, double start, double end, double t) {
        DoubleUnaryOperator easing = Easing.find(curve);
        return easing == null ? null : start + (end - start) * easing.applyAsDouble(t);
    }

    private static double argument(List<Value> arguments, int index) {
        return index < arguments.size() ? arguments.get(index).asNumber() : 0;
    }

    private static double minAngle(double degrees) {
        return degrees - Math.floor((degrees + 180) / 360) * 360;
    }

    private double random(double low, double high) {
        return low + random.nextDouble() * (high - low);
    }

    private double randomInteger(double low, double high) {
        long min = (int) Math.min(low, high);
        long max = (int) Math.max(low, high);
        return random.nextLong(min, max + 1);
    }

    private double dice(double count, double low, double high, boolean integer) {
        int rolls = (int) Math.min(count, MAX_DICE);
        double sum = 0;

        for (int i = 0; i < rolls; i++) {
            sum += integer ? randomInteger(low, high) : random(low, high);
        }

        return sum;
    }
}
