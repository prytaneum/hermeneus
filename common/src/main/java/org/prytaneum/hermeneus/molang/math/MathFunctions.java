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
    private static final int MAX_DICE = 1024;

    private final RandomGenerator random;
    private final Set<String> unknown = ConcurrentHashMap.newKeySet();

    public MathFunctions(RandomGenerator random) {
        this.random = random;
    }

    @Override
    public @Nullable Value resolve(String name, List<Value> arguments) {
        double a = argument(arguments, 0);
        double b = argument(arguments, 1);
        double c = argument(arguments, 2);
        Value result = evaluate(name, a, b, c);

        if (result == null) {
            if (name.startsWith(PREFIX) && unknown.add(name)) {
                Constants.LOG.warn("Unknown Molang function {}", name);
            }

            return null;
        }

        return result;
    }

    private @Nullable Value evaluate(String name, double a, double b, double c) {
        return switch (name) {
            case "math.pi" -> Value.of(Math.PI);
            case "math.abs" -> Value.of(Math.abs(a));
            case "math.ceil" -> Value.of(Math.ceil(a));
            case "math.floor" -> Value.of(Math.floor(a));
            case "math.sqrt" -> Value.of(Math.sqrt(a));
            case "math.exp" -> Value.of(Math.exp(a));
            case "math.ln" -> Value.of(Math.log(a));
            case "math.pow" -> Value.of(Math.pow(a, b));
            case "math.round" -> Value.of((double) Math.round(a));
            case "math.trunc" -> Value.of(a < 0 ? Math.ceil(a) : Math.floor(a));
            case "math.sin" -> Value.of(Math.sin(Math.toRadians(a)));
            case "math.cos" -> Value.of(Math.cos(Math.toRadians(a)));
            case "math.asin" -> Value.of(Math.toDegrees(Math.asin(a)));
            case "math.acos" -> Value.of(Math.toDegrees(Math.acos(a)));
            case "math.atan" -> Value.of(Math.toDegrees(Math.atan(a)));
            case "math.atan2" -> Value.of(Math.toDegrees(Math.atan2(a, b)));
            case "math.min" -> Value.of(Math.min(a, b));
            case "math.max" -> Value.of(Math.max(a, b));
            case "math.clamp" -> Value.of(Math.min(Math.max(a, b), c));
            case "math.mod" -> Value.of(b == 0 ? 0 : a % b);
            case "math.sign" -> Value.of(a > 0 ? 1.0 : -1.0);
            case "math.copy_sign" -> Value.of(Math.copySign(a, b));
            case "math.lerp" -> Value.of(a + (b - a) * c);
            case "math.inverse_lerp" -> Value.of(a == b ? 0 : (c - a) / (b - a));
            case "math.min_angle" -> Value.of(minAngle(a));
            case "math.lerprotate" -> Value.of(a + minAngle(b - a) * c);
            case "math.hermite_blend" -> Value.of(3 * a * a - 2 * a * a * a);
            case "math.random" -> Value.of(random(a, b));
            case "math.random_integer" -> Value.of(randomInteger(a, b));
            case "math.die_roll" -> Value.of(dice(a, b, c, false));
            case "math.die_roll_integer" -> Value.of(dice(a, b, c, true));
            default -> ease(name, a, b, c);
        };
    }

    private static @Nullable Value ease(String name, double start, double end, double t) {
        DoubleUnaryOperator easing = Easing.find(name);
        return easing == null ? null : Value.of(start + (end - start) * easing.applyAsDouble(t));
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
