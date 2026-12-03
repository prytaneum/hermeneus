package org.prytaneum.hermeneus.geometry.parse;

import java.util.EnumMap;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.joml.Vector2fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.geometry.Cube;
import org.prytaneum.hermeneus.geometry.CubeUv;
import org.prytaneum.hermeneus.geometry.Face;
import org.prytaneum.hermeneus.geometry.FaceUv;
import org.prytaneum.hermeneus.json.Json;
import org.prytaneum.hermeneus.json.JsonException;

final class CubeParser {

    private static final int QUARTER_TURN = 90;

    private CubeParser() {
    }

    static Cube parse(JsonObject json) {
        Vector3fc origin = Json.vec3(json, "origin");
        Vector3fc size = Json.vec3(json, "size");
        Vector3fc pivot = json.has("pivot") ? Json.vec3(json, "pivot") : new Vector3f(origin).fma(0.5f, size);

        return new Cube(
            origin,
            size,
            uv(json.get("uv")),
            json.has("inflate") ? Float.valueOf(Json.floatOr(json, "inflate", 0f)) : null,
            json.has("mirror") ? Boolean.valueOf(Json.boolOr(json, "mirror", false)) : null,
            Json.vec3Or(json, "rotation", new Vector3f()),
            pivot
        );
    }

    private static CubeUv uv(@Nullable JsonElement element) {
        if (element == null) {
            return new CubeUv.Box(0f, 0f);
        }

        if (element instanceof JsonArray) {
            Vector2fc box = Json.vec2At(element, "uv");
            return new CubeUv.Box(box.x(), box.y());
        }

        var faces = new EnumMap<Face, FaceUv>(Face.class);

        for (Map.Entry<String, JsonElement> entry : Json.objectAt(element, "uv").entrySet()) {
            Face face = Face.byName(entry.getKey())
                .orElseThrow(() -> new JsonException("'uv." + entry.getKey() + "' is not a cube face"));
            faces.put(face, faceUv(Json.objectAt(entry.getValue(), "uv." + entry.getKey())));
        }

        return new CubeUv.PerFace(faces);
    }

    private static FaceUv faceUv(JsonObject json) {
        int rotation = Json.intOr(json, "uv_rotation", 0);

        if (rotation % QUARTER_TURN != 0) {
            throw new JsonException("'uv_rotation' must be a multiple of 90");
        }

        rotation = Math.floorMod(rotation, 360);

        return new FaceUv(
            Json.vec2(json, "uv"),
            json.has("uv_size") ? Json.vec2(json, "uv_size") : null,
            Json.stringOrNull(json, "material_instance"),
            rotation
        );
    }
}
