package org.prytaneum.hermeneus.geometry.parse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.geometry.Bone;
import org.prytaneum.hermeneus.geometry.Cube;
import org.prytaneum.hermeneus.geometry.Locator;
import org.prytaneum.hermeneus.geometry.PolyMesh;
import org.prytaneum.hermeneus.geometry.TextureMesh;
import org.prytaneum.hermeneus.json.Json;
import org.prytaneum.hermeneus.json.JsonException;

final class BoneParser {

    private final Consumer<String> problems;

    BoneParser(Consumer<String> problems) {
        this.problems = problems;
    }

    Optional<Bone> parse(JsonElement element) {
        try {
            return Optional.of(bone(Json.objectAt(element, "bone")));
        } catch (JsonException e) {
            problems.accept("Skipped a bone: " + e.getMessage());
            return Optional.empty();
        }
    }

    private Bone bone(JsonObject json) {
        String name = Json.stringOr(json, "name", "");

        if (name.isBlank()) {
            throw new JsonException("'name' must be a non-blank string");
        }

        return new Bone(
            name,
            Json.stringOrNull(json, "parent"),
            Json.vec3Or(json, "pivot", new Vector3f()),
            Json.vec3Or(json, "rotation", new Vector3f()),
            json.has("bind_pose_rotation") ? Json.vec3(json, "bind_pose_rotation") : null,
            Json.boolOr(json, "mirror", false),
            Json.floatOr(json, "inflate", 0f),
            Json.boolOr(json, "neverRender", false),
            cubes(json, name),
            locators(json, name),
            Json.stringOrNull(json, "binding"),
            polyMesh(json, name),
            textureMeshes(json, name)
        );
    }

    private List<Cube> cubes(JsonObject json, String bone) {
        JsonArray array = Json.arrayOr(json, "cubes", new JsonArray());
        var cubes = new ArrayList<Cube>(array.size());

        for (int i = 0; i < array.size(); i++) {
            try {
                cubes.add(CubeParser.parse(Json.objectAt(array.get(i), "cube")));
            } catch (JsonException e) {
                problems.accept("Skipped cube " + i + " of bone '" + bone + "': " + e.getMessage());
            }
        }

        return cubes;
    }

    private Map<String, Locator> locators(JsonObject json, String bone) {
        var locators = new HashMap<String, Locator>();

        for (Map.Entry<String, JsonElement> entry : Json.objectOr(json, "locators", new JsonObject()).entrySet()) {
            try {
                locators.put(entry.getKey(), locator(entry.getValue(), entry.getKey()));
            } catch (JsonException e) {
                problems.accept("Skipped locator '" + entry.getKey() + "' of bone '" + bone + "': " + e.getMessage());
            }
        }

        return locators;
    }

    private static Locator locator(JsonElement element, String name) {
        if (element instanceof JsonArray) {
            return new Locator(Json.vec3At(element, name), new Vector3f(), false);
        }

        JsonObject json = Json.objectAt(element, name);

        return new Locator(
            Json.vec3Or(json, "offset", new Vector3f()),
            Json.vec3Or(json, "rotation", new Vector3f()),
            Json.boolOr(json, "ignore_inherited_scale", false)
        );
    }

    private @Nullable PolyMesh polyMesh(JsonObject json, String bone) {
        if (!json.has("poly_mesh")) {
            return null;
        }

        try {
            return PolyMeshParser.parse(Json.objectAt(json.get("poly_mesh"), "poly_mesh"));
        } catch (JsonException e) {
            problems.accept("Skipped the poly mesh of bone '" + bone + "': " + e.getMessage());
            return null;
        }
    }

    private List<TextureMesh> textureMeshes(JsonObject json, String bone) {
        JsonArray array = Json.arrayOr(json, "texture_meshes", new JsonArray());
        var meshes = new ArrayList<TextureMesh>(array.size());

        for (int i = 0; i < array.size(); i++) {
            try {
                meshes.add(textureMesh(Json.objectAt(array.get(i), "texture mesh")));
            } catch (JsonException e) {
                problems.accept("Skipped texture mesh " + i + " of bone '" + bone + "': " + e.getMessage());
            }
        }

        return meshes;
    }

    private static TextureMesh textureMesh(JsonObject json) {
        String texture = Json.stringOr(json, "texture", "");

        if (texture.isBlank()) {
            throw new JsonException("'texture' must be a non-blank string");
        }

        Vector3fc unit = new Vector3f(1f, 1f, 1f);

        return new TextureMesh(
            texture,
            Json.vec3Or(json, "position", new Vector3f()),
            Json.vec3Or(json, "local_pivot", new Vector3f()),
            Json.vec3Or(json, "rotation", new Vector3f()),
            Json.vec3Or(json, "scale", unit),
            Json.boolOr(json, "use_pixel_depth", false)
        );
    }
}
