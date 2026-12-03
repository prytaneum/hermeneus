package org.prytaneum.hermeneus.client.render.bake;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.geometry.Geometry;
import org.prytaneum.hermeneus.pack.definition.DefinitionSet;

/**
 * Bakes geometries on first use. One instance per definitions snapshot, so a reload drops it.
 */
public final class BakedGeometries {

    private final DefinitionSet<Geometry> geometries;
    private final ConcurrentHashMap<String, Optional<BakedGeometry>> cache = new ConcurrentHashMap<>();

    public BakedGeometries(DefinitionSet<Geometry> geometries) {
        this.geometries = geometries;
    }

    public Optional<BakedGeometry> get(String identifier) {
        Optional<BakedGeometry> cached = cache.get(identifier);

        if (cached != null) {
            return cached;
        }

        Geometry geometry = geometries.byIdentifier().get(identifier);

        if (geometry == null) {
            return Optional.empty();
        }

        return cache.computeIfAbsent(identifier, key -> bake(geometry));
    }

    private static Optional<BakedGeometry> bake(Geometry geometry) {
        try {
            return Optional.of(GeometryBaker.bake(geometry));
        } catch (RuntimeException e) {
            Constants.LOG.warn("Could not bake geometry '{}'", geometry.identifier(), e);
            return Optional.empty();
        }
    }
}
