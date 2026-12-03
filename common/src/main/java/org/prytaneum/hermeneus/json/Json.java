package org.prytaneum.hermeneus.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.joml.Vector2f;
import org.joml.Vector2fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public final class Json {

    private Json() {
    }

    public static Vector3fc vec3(JsonObject json, String key) {
        return vec3At(json.get(key), key);
    }

    public static Vector3fc vec3Or(JsonObject json, String key, Vector3fc fallback) {
        return json.has(key) ? vec3(json, key) : fallback;
    }

    public static Vector3fc vec3At(@Nullable JsonElement element, String path) {
        if (!(element instanceof JsonArray array) || array.size() != 3) {
            throw new JsonException("'" + path + "' must be an array of 3 numbers");
        }

        return new Vector3f(
            number(array.get(0), path + "[0]"),
            number(array.get(1), path + "[1]"),
            number(array.get(2), path + "[2]")
        );
    }

    public static Vector2fc vec2(JsonObject json, String key) {
        return vec2At(json.get(key), key);
    }

    public static Vector2fc vec2At(@Nullable JsonElement element, String path) {
        if (!(element instanceof JsonArray array) || array.size() != 2) {
            throw new JsonException("'" + path + "' must be an array of 2 numbers");
        }

        return new Vector2f(number(array.get(0), path + "[0]"), number(array.get(1), path + "[1]"));
    }

    public static float floatOr(JsonObject json, String key, float fallback) {
        JsonElement element = json.get(key);

        return element == null ? fallback : number(element, key);
    }

    public static int intAt(@Nullable JsonElement element, String path) {
        if (element instanceof JsonPrimitive primitive && primitive.isNumber()) {
            double value = primitive.getAsDouble();

            if (value == Math.rint(value) && Math.abs(value) <= Integer.MAX_VALUE) {
                return (int) value;
            }
        }

        throw new JsonException("'" + path + "' must be an integer");
    }

    public static int intOr(JsonObject json, String key, int fallback) {
        JsonElement element = json.get(key);

        return element == null ? fallback : intAt(element, key);
    }

    public static boolean boolOr(JsonObject json, String key, boolean fallback) {
        JsonElement element = json.get(key);

        if (element == null) {
            return fallback;
        }

        if (element instanceof JsonPrimitive primitive && primitive.isBoolean()) {
            return primitive.getAsBoolean();
        }

        throw new JsonException("'" + key + "' must be a boolean");
    }

    public static String stringOr(JsonObject json, String key, String fallback) {
        JsonElement element = json.get(key);

        if (element == null) {
            return fallback;
        }

        if (element instanceof JsonPrimitive primitive && primitive.isString()) {
            return primitive.getAsString();
        }

        throw new JsonException("'" + key + "' must be a string");
    }

    public static @Nullable String stringOrNull(JsonObject json, String key) {
        JsonElement element = json.get(key);

        if (element == null) {
            return null;
        }

        if (element instanceof JsonPrimitive primitive && primitive.isString()) {
            return primitive.getAsString();
        }

        throw new JsonException("'" + key + "' must be a string");
    }

    public static JsonObject objectAt(@Nullable JsonElement element, String path) {
        if (element instanceof JsonObject object) {
            return object;
        }

        throw new JsonException("'" + path + "' must be an object");
    }

    public static JsonObject objectOr(JsonObject json, String key, JsonObject fallback) {
        JsonElement element = json.get(key);

        if (element == null) {
            return fallback;
        }

        if (element instanceof JsonObject object) {
            return object;
        }

        throw new JsonException("'" + key + "' must be an object");
    }

    public static JsonArray arrayOr(JsonObject json, String key, JsonArray fallback) {
        JsonElement element = json.get(key);

        if (element == null) {
            return fallback;
        }

        if (element instanceof JsonArray array) {
            return array;
        }

        throw new JsonException("'" + key + "' must be an array");
    }

    private static float number(JsonElement element, String path) {
        if (element instanceof JsonPrimitive primitive && primitive.isNumber()) {
            float value = primitive.getAsFloat();

            if (Float.isFinite(value)) {
                return value;
            }
        }

        throw new JsonException("'" + path + "' must be a finite number");
    }
}
