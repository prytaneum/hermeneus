package org.prytaneum.hermeneus.geometry.parse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.joml.Vector3f;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.geometry.Bone;
import org.prytaneum.hermeneus.geometry.Geometry;
import org.prytaneum.hermeneus.geometry.VisibleBounds;
import org.prytaneum.hermeneus.json.Json;
import org.prytaneum.hermeneus.json.JsonException;
import org.prytaneum.hermeneus.pack.definition.Definition;
import org.prytaneum.hermeneus.pack.definition.DefinitionReader;
import org.prytaneum.hermeneus.pack.definition.SemVer;

final class GeometryReader implements DefinitionReader<GeometrySource> {

    private static final String MODERN_KEY = "minecraft:geometry";
    private static final int MODERN_TEXTURE_SIZE = 16;
    private static final int LEGACY_TEXTURE_SIZE = 64;
    private static final int MAX_BONES = 1_024;
    private static final int MAX_CUBES = 16_384;
    private static final int MAX_POLYGONS = 65_536;

    @Override
    public String folder() {
        return "models";
    }

    @Override
    public List<Definition<GeometrySource>> read(JsonObject file) {
        return file.has(MODERN_KEY) ? readModern(file) : readLegacy(file);
    }

    static Geometry parseLegacy(String identifier, JsonObject json) {
        try {
            return build(
                identifier,
                Json.arrayOr(json, "bones", new JsonArray()),
                textureSize(json, "texturewidth", LEGACY_TEXTURE_SIZE),
                textureSize(json, "textureheight", LEGACY_TEXTURE_SIZE),
                bounds(json)
            );
        } catch (JsonException e) {
            throw new JsonException("'" + identifier + "': " + e.getMessage(), e);
        }
    }

    private static List<Definition<GeometrySource>> readModern(JsonObject file) {
        if (!(file.get(MODERN_KEY) instanceof JsonArray entries)) {
            throw new JsonException("'" + MODERN_KEY + "' must be an array");
        }

        var definitions = new ArrayList<Definition<GeometrySource>>(entries.size());

        for (int i = 0; i < entries.size(); i++) {
            try {
                Geometry geometry = parseModern(Json.objectAt(entries.get(i), MODERN_KEY + "[" + i + "]"));
                var source = new GeometrySource.Parsed(geometry);
                definitions.add(new Definition<>(geometry.identifier(), SemVer.ABSENT, source));
            } catch (JsonException e) {
                Constants.LOG.warn("Skipping geometry {} of {}: {}", i, MODERN_KEY, e.getMessage());
            }
        }

        return definitions;
    }

    private static Geometry parseModern(JsonObject json) {
        JsonObject description = Json.objectAt(json.get("description"), "description");
        String identifier = Json.stringOr(description, "identifier", "");

        if (identifier.isBlank()) {
            throw new JsonException("'description.identifier' must be a non-blank string");
        }

        try {
            return build(
                identifier,
                Json.arrayOr(json, "bones", new JsonArray()),
                textureSize(description, "texture_width", MODERN_TEXTURE_SIZE),
                textureSize(description, "texture_height", MODERN_TEXTURE_SIZE),
                bounds(description)
            );
        } catch (JsonException e) {
            throw new JsonException("'" + identifier + "': " + e.getMessage(), e);
        }
    }

    private static List<Definition<GeometrySource>> readLegacy(JsonObject file) {
        var definitions = new ArrayList<Definition<GeometrySource>>();

        for (Map.Entry<String, JsonElement> entry : file.entrySet()) {
            String key = entry.getKey();

            if (key.equals("format_version") || key.equals("debug")) {
                continue;
            }

            try {
                definitions.add(legacyDefinition(key, Json.objectAt(entry.getValue(), key)));
            } catch (JsonException e) {
                Constants.LOG.warn("Skipping geometry '{}': {}", key, e.getMessage());
            }
        }

        return definitions;
    }

    private static Definition<GeometrySource> legacyDefinition(String key, JsonObject json) {
        int colon = key.indexOf(':');
        String identifier = colon < 0 ? key : key.substring(0, colon);
        String parent = colon < 0 ? null : key.substring(colon + 1);

        if (identifier.isBlank() || parent != null && (parent.isBlank() || parent.indexOf(':') >= 0)) {
            throw new JsonException("not a 'geometry.name' or 'geometry.name:geometry.parent' key");
        }

        return new Definition<>(identifier, SemVer.ABSENT, new GeometrySource.Legacy(parent, json));
    }

    private static Geometry build(
        String identifier, JsonArray boneArray, int textureWidth, int textureHeight, VisibleBounds bounds
    ) {
        if (boneArray.size() > MAX_BONES) {
            throw new JsonException("has " + boneArray.size() + " bones, the limit is " + MAX_BONES);
        }

        var problems = new ArrayList<String>();
        var parser = new BoneParser(problems::add);
        var parsed = new ArrayList<Bone>(boneArray.size());

        for (JsonElement element : boneArray) {
            parser.parse(element).ifPresent(parsed::add);
        }

        List<Bone> bones = BoneHierarchy.repair(parsed, problems::add);
        checkTotals(bones);

        if (!problems.isEmpty()) {
            Constants.LOG.warn(
                "Geometry '{}' has {} problem(s), the first: {}", identifier, problems.size(), problems.getFirst()
            );
            problems.forEach(problem -> Constants.LOG.debug("Geometry '{}': {}", identifier, problem));
        }

        return new Geometry(identifier, textureWidth, textureHeight, bounds, bones);
    }

    private static int textureSize(JsonObject json, String key, int fallback) {
        int size = Json.intOr(json, key, fallback);

        if (size <= 0) {
            Constants.LOG.debug("'{}' is {}, using the default {}", key, size, fallback);
            return fallback;
        }

        return size;
    }

    private static VisibleBounds bounds(JsonObject json) {
        return new VisibleBounds(
            Json.floatOr(json, "visible_bounds_width", 0f),
            Json.floatOr(json, "visible_bounds_height", 0f),
            Json.vec3Or(json, "visible_bounds_offset", new Vector3f())
        );
    }

    private static void checkTotals(List<Bone> bones) {
        int cubes = bones.stream().mapToInt(bone -> bone.cubes().size()).sum();
        int polygons = bones.stream()
            .mapToInt(bone -> bone.polyMesh() == null ? 0 : bone.polyMesh().polygons().size())
            .sum();

        if (cubes > MAX_CUBES) {
            throw new JsonException("has " + cubes + " cubes, the limit is " + MAX_CUBES);
        }

        if (polygons > MAX_POLYGONS) {
            throw new JsonException("has " + polygons + " poly-mesh polygons, the limit is " + MAX_POLYGONS);
        }
    }
}
