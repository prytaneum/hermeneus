package org.prytaneum.hermeneus.molang.runtime;

import java.util.List;

import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface Bindings {

    @Nullable Value resolve(String name, List<Value> arguments);
}
