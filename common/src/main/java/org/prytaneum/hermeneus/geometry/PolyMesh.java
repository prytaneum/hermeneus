package org.prytaneum.hermeneus.geometry;

import java.util.List;

import org.joml.Vector2fc;
import org.joml.Vector3fc;

public record PolyMesh(
    boolean normalizedUvs,
    List<Vector3fc> positions,
    List<Vector3fc> normals,
    List<Vector2fc> uvs,
    List<Polygon> polygons
) {

    public PolyMesh {
        positions = List.copyOf(positions);
        normals = List.copyOf(normals);
        uvs = List.copyOf(uvs);
        polygons = List.copyOf(polygons);
    }

    public record Polygon(List<Vertex> vertices) {

        public Polygon {
            vertices = List.copyOf(vertices);
        }
    }

    public record Vertex(int position, int normal, int uv) {
    }
}
