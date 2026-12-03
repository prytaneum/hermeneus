package org.prytaneum.hermeneus.molang.runtime;

import java.util.List;

import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface Bindings {

    @Nullable Value resolve(String name, List<Value> arguments);

    default Bindings or(Bindings next) {
        return (name, arguments) -> {
            Value value = resolve(name, arguments);
            return value != null ? value : next.resolve(name, arguments);
        };
    }
}
