package org.prytaneum.hermeneus.geometry.parse;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.joml.Vector2fc;
import org.joml.Vector3fc;
import org.prytaneum.hermeneus.geometry.PolyMesh;
import org.prytaneum.hermeneus.json.Json;
import org.prytaneum.hermeneus.json.JsonException;

final class PolyMeshParser {

    private PolyMeshParser() {
    }

    static PolyMesh parse(JsonObject json) {
        List<Vector3fc> positions = list(json, "positions", Json::vec3At);
        List<Vector3fc> normals = list(json, "normals", Json::vec3At);
        List<Vector2fc> uvs = list(json, "uvs", Json::vec2At);

        return new PolyMesh(
            Json.boolOr(json, "normalized_uvs", false),
            positions,
            normals,
            uvs,
            polygons(json.get("polys"), positions.size(), normals.size(), uvs.size())
        );
    }

    private static <T> List<T> list(JsonObject json, String key, BiFunction<JsonElement, String, T> element) {
        JsonArray array = Json.arrayOr(json, key, new JsonArray());
        var result = new ArrayList<T>(array.size());

        for (int i = 0; i < array.size(); i++) {
            result.add(element.apply(array.get(i), key + "[" + i + "]"));
        }

        return result;
    }

    private static List<PolyMesh.Polygon> polygons(JsonElement polys, int positions, int normals, int uvs) {
        if (polys instanceof JsonPrimitive primitive && primitive.isString()) {
            return sequential(primitive.getAsString(), positions, normals, uvs);
        }

        if (!(polys instanceof JsonArray array)) {
            throw new JsonException("'polys' must be an array or \"tri_list\" or \"quad_list\"");
        }

        var result = new ArrayList<PolyMesh.Polygon>(array.size());

        for (int i = 0; i < array.size(); i++) {
            result.add(polygon(array.get(i), "polys[" + i + "]", positions, normals, uvs));
        }

        return result;
    }

    private static List<PolyMesh.Polygon> sequential(String kind, int positions, int normals, int uvs) {
        int corners = switch (kind) {
            case "tri_list" -> 3;
            case "quad_list" -> 4;
            default -> throw new JsonException("'polys' must be an array or \"tri_list\" or \"quad_list\"");
        };

        if (positions != normals || positions != uvs || positions % corners != 0) {
            throw new JsonException("'" + kind + "' needs equally long positions, normals and uvs, in groups of "
                + corners);
        }

        var result = new ArrayList<PolyMesh.Polygon>(positions / corners);

        for (int start = 0; start < positions; start += corners) {
            var vertices = new ArrayList<PolyMesh.Vertex>(corners);

            for (int corner = start; corner < start + corners; corner++) {
                vertices.add(new PolyMesh.Vertex(corner, corner, corner));
            }

            result.add(new PolyMesh.Polygon(vertices));
        }

        return result;
    }

    private static PolyMesh.Polygon polygon(JsonElement element, String path, int positions, int normals, int uvs) {
        if (!(element instanceof JsonArray array) || array.size() < 3 || array.size() > 4) {
            throw new JsonException("'" + path + "' must have 3 or 4 vertices");
        }

        var vertices = new ArrayList<PolyMesh.Vertex>(array.size());

        for (int i = 0; i < array.size(); i++) {
            String vertexPath = path + "[" + i + "]";

            if (!(array.get(i) instanceof JsonArray indices) || indices.size() != 3) {
                throw new JsonException("'" + vertexPath + "' must be [position, normal, uv] indices");
            }

            vertices.add(new PolyMesh.Vertex(
                index(indices.get(0), vertexPath + "[0]", positions),
                index(indices.get(1), vertexPath + "[1]", normals),
                index(indices.get(2), vertexPath + "[2]", uvs)
            ));
        }

        return new PolyMesh.Polygon(vertices);
    }

    private static int index(JsonElement element, String path, int size) {
        int index = Json.intAt(element, path);

        if (index < 0 || index >= size) {
            throw new JsonException("'" + path + "' is out of range");
        }

        return index;
    }
}
