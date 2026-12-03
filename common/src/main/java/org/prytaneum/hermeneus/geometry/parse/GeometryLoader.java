package org.prytaneum.hermeneus.geometry.parse;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonObject;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.geometry.Geometry;
import org.prytaneum.hermeneus.json.JsonException;
import org.prytaneum.hermeneus.pack.definition.DefinitionLoading;
import org.prytaneum.hermeneus.pack.definition.DefinitionSet;
import org.prytaneum.hermeneus.pack.load.PackStack;

public final class GeometryLoader {

    private GeometryLoader() {
    }

    public static DefinitionSet<Geometry> load(PackStack stack) {
        DefinitionSet<GeometrySource> sources = DefinitionLoading.load(stack, new GeometryReader());
        var inheritance = new LegacyInheritance(sources.byIdentifier());
        var geometries = new HashMap<String, Geometry>();

        sources.byIdentifier().forEach((identifier, source) -> {
            switch (source) {
                case GeometrySource.Parsed parsed -> geometries.put(identifier, parsed.geometry());
                case GeometrySource.Legacy _ -> addLegacy(identifier, inheritance, geometries);
            }
        });

        return new DefinitionSet<>(geometries);
    }

    private static void addLegacy(String identifier, LegacyInheritance inheritance, Map<String, Geometry> geometries) {
        JsonObject json = inheritance.resolve(identifier);

        if (json == null) {
            return;
        }

        try {
            geometries.put(identifier, GeometryReader.parseLegacy(identifier, json));
        } catch (JsonException e) {
            Constants.LOG.warn("Skipping geometry {}", e.getMessage());
        }
    }
}
