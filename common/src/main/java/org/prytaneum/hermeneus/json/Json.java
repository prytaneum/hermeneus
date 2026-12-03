package org.prytaneum.hermeneus.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class Json {

    private Json() {
    }

    public static Vector3fc vec3(JsonObject json, String key) {
        if (!(json.get(key) instanceof JsonArray array) || array.size() != 3) {
            throw new JsonException("'" + key + "' must be an array of 3 numbers");
        }

        return new Vector3f(
            number(array.get(0), key + "[0]"),
            number(array.get(1), key + "[1]"),
            number(array.get(2), key + "[2]")
        );
    }

    public static float floatOr(JsonObject json, String key, float fallback) {
        JsonElement element = json.get(key);

        return element == null ? fallback : number(element, key);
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
