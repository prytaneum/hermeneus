package org.prytaneum.hermeneus.pack.definition;

import java.util.Map;
import java.util.Optional;

public record DefinitionSet<T>(Map<String, T> byIdentifier) {

    public DefinitionSet {
        byIdentifier = Map.copyOf(byIdentifier);
    }

    public Optional<T> get(String identifier) {
        return Optional.ofNullable(byIdentifier.get(identifier));
    }
}
