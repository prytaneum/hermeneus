package org.prytaneum.hermeneus.client.render.bake;

import java.util.List;

import org.joml.Vector2fc;
import org.joml.Vector3fc;
import org.prytaneum.hermeneus.geometry.PolyMesh;

final class PolyMeshBaker {

    private PolyMeshBaker() {
    }

    static void bake(PolyMesh mesh, int textureWidth, int textureHeight, QuadWriter out) {
        float uScale = mesh.normalizedUvs() ? 1f : 1f / textureWidth;
        float vScale = mesh.normalizedUvs() ? 1f : 1f / textureHeight;

        for (PolyMesh.Polygon polygon : mesh.polygons()) {
            List<PolyMesh.Vertex> vertices = polygon.vertices();

            for (int corner = 0; corner < FaceLayout.CORNERS; corner++) {
                PolyMesh.Vertex vertex = vertices.get(Math.min(corner, vertices.size() - 1));
                Vector3fc position = mesh.positions().get(vertex.position());
                Vector3fc normal = mesh.normals().get(vertex.normal());
                Vector2fc uv = mesh.uvs().get(vertex.uv());

                out.vertex(
                    Units.toBlocks(-position.x()), Units.toBlocks(position.y()), Units.toBlocks(position.z()),
                    uv.x() * uScale, uv.y() * vScale,
                    -normal.x(), normal.y(), normal.z()
                );
            }
        }
    }
}
