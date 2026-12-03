package org.prytaneum.hermeneus.molang.runtime;

public record Environment(Struct variables, Struct context, Bindings bindings) {
}
