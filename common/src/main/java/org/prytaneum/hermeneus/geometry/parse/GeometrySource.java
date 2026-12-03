package org.prytaneum.hermeneus.geometry.parse;

import com.google.gson.JsonObject;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.geometry.Geometry;

sealed interface GeometrySource {

    record Parsed(Geometry geometry) implements GeometrySource {
    }

    record Legacy(@Nullable String parent, JsonObject json) implements GeometrySource {
    }
}
