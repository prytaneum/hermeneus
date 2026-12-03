package org.prytaneum.hermeneus.pack.definition;

import java.util.Objects;

import org.prytaneum.hermeneus.json.JsonException;

public record Definition<T>(String identifier, SemVer minEngineVersion, T value) {

    public Definition {
        Objects.requireNonNull(identifier, "identifier");
        Objects.requireNonNull(minEngineVersion, "minEngineVersion");
        Objects.requireNonNull(value, "value");

        if (identifier.isBlank()) {
            throw new JsonException("A definition identifier must not be blank");
        }
    }
}
