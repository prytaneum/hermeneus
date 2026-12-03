package org.prytaneum.hermeneus.molang.query;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.molang.runtime.Value;

@FunctionalInterface
public interface Query<C> {

    @Nullable Value evaluate(C context, List<Value> arguments);
}
