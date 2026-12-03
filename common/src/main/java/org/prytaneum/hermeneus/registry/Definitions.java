package org.prytaneum.hermeneus.registry;

import org.prytaneum.hermeneus.molang.ExpressionCache;
import org.prytaneum.hermeneus.pack.load.PackStack;

public record Definitions(PackStack stack, ExpressionCache molang) implements AutoCloseable {

    @Override
    public void close() {
        stack.close();
    }
}
