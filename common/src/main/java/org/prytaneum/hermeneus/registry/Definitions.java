package org.prytaneum.hermeneus.registry;

import org.prytaneum.hermeneus.geometry.Geometry;
import org.prytaneum.hermeneus.geometry.parse.GeometryLoader;
import org.prytaneum.hermeneus.molang.ExpressionCache;
import org.prytaneum.hermeneus.pack.definition.DefinitionSet;
import org.prytaneum.hermeneus.pack.load.PackStack;

public record Definitions(
    PackStack stack,
    ExpressionCache molang,
    DefinitionSet<Geometry> geometries
) implements AutoCloseable {

    public static Definitions load(PackStack stack) {
        try {
            return new Definitions(stack, new ExpressionCache(), GeometryLoader.load(stack));
        } catch (RuntimeException e) {
            stack.close();
            throw e;
        }
    }

    @Override
    public void close() {
        stack.close();
    }
}
