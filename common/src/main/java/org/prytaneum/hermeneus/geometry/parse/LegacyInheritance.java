package org.prytaneum.hermeneus.geometry.parse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.json.Json;
import org.prytaneum.hermeneus.json.JsonException;

final class LegacyInheritance {

    private final Map<String, GeometrySource> sources;
    private final Map<String, @Nullable JsonObject> resolved = new HashMap<>();

    LegacyInheritance(Map<String, GeometrySource> sources) {
        this.sources = sources;
    }

    @Nullable JsonObject resolve(String identifier) {
        var chain = new ArrayList<String>();
        var visited = new LinkedHashSet<String>();
        @Nullable JsonObject base = null;
        String current = identifier;

        while (true) {
            if (resolved.containsKey(current)) {
                base = resolved.get(current);

                if (chain.isEmpty()) {
                    return base;
                }

                if (base == null) {
                    return skip(chain, chain.size() - 1, "its parent '" + current + "' was skipped");
                }

                break;
            }

            if (!visited.add(current)) {
                return skip(chain, chain.size() - 1, "its parents form a cycle through '" + current + "'");
            }

            GeometrySource source = sources.get(current);

            if (source == null) {
                return skip(chain, chain.size() - 1, "its parent '" + current + "' is missing");
            }

            if (!(source instanceof GeometrySource.Legacy legacy)) {
                return skip(chain, chain.size() - 1, "its parent '" + current + "' is not a 1.8.0 geometry");
            }

            chain.add(current);

            if (legacy.parent() == null) {
                break;
            }

            current = legacy.parent();
        }

        for (int i = chain.size() - 1; i >= 0; i--) {
            var legacy = (GeometrySource.Legacy) sources.get(chain.get(i));

            try {
                base = base == null ? legacy.json() : merge(base, legacy.json());
            } catch (JsonException e) {
                return skip(chain, i, e.getMessage());
            }

            resolved.put(chain.get(i), base);
        }

        return base;
    }

    private @Nullable JsonObject skip(List<String> chain, int cause, String reason) {
        for (int i = cause; i >= 0; i--) {
            resolved.put(chain.get(i), null);
        }

        Constants.LOG.warn("Skipping geometry '{}': {}", chain.get(cause), reason);

        for (int i = cause - 1; i >= 0; i--) {
            Constants.LOG.warn("Skipping geometry '{}': its parent '{}' was skipped", chain.get(i), chain.get(i + 1));
        }

        return null;
    }

    private static JsonObject merge(JsonObject parent, JsonObject child) {
        var merged = new JsonObject();
        parent.entrySet().forEach(entry -> merged.add(entry.getKey(), entry.getValue()));
        child.entrySet().forEach(entry -> merged.add(entry.getKey(), entry.getValue()));

        if (parent.has("bones") || child.has("bones")) {
            merged.add("bones", mergeBones(
                Json.arrayOr(parent, "bones", new JsonArray()), Json.arrayOr(child, "bones", new JsonArray())
            ));
        }

        return merged;
    }

    private static JsonArray mergeBones(JsonArray parent, JsonArray child) {
        var bones = new ArrayList<JsonElement>(parent.asList());
        var indices = new HashMap<String, Integer>();

        for (int i = 0; i < bones.size(); i++) {
            String name = nameOf(bones.get(i));

            if (name != null) {
                indices.putIfAbsent(name, i);
            }
        }

        for (JsonElement bone : child) {
            String name = nameOf(bone);
            Integer index = name == null ? null : indices.get(name);

            if (index == null) {
                bones.add(bone);
            } else {
                bones.set(index, mergeBone(bones.get(index).getAsJsonObject(), bone.getAsJsonObject()));
            }
        }

        var array = new JsonArray(bones.size());
        bones.forEach(array::add);

        return array;
    }

    private static JsonObject mergeBone(JsonObject parent, JsonObject child) {
        var merged = new JsonObject();
        boolean reset = child.get("reset") instanceof JsonPrimitive flag && flag.isBoolean() && flag.getAsBoolean();

        parent.entrySet().stream()
            .filter(entry -> !(reset && entry.getKey().equals("cubes")))
            .forEach(entry -> merged.add(entry.getKey(), entry.getValue()));
        child.entrySet().forEach(entry -> merged.add(entry.getKey(), entry.getValue()));

        return merged;
    }

    private static @Nullable String nameOf(JsonElement bone) {
        if (bone instanceof JsonObject object
            && object.get("name") instanceof JsonPrimitive name
            && name.isString()) {
            return name.getAsString();
        }

        return null;
    }
}
