package org.prytaneum.hermeneus.molang.runtime;

import java.util.List;

public sealed interface Value permits Value.Number, Value.Text, Value.Array, Value.Entity, Struct {

    Number ZERO = new Number(0);
    Number ONE = new Number(1);

    static Number of(boolean value) {
        return value ? ONE : ZERO;
    }

    static Number of(double value) {
        return new Number(value);
    }

    default double asNumber() {
        return this instanceof Number(double value) ? value : 0;
    }

    default boolean asBoolean() {
        return asNumber() != 0;
    }

    record Number(double value) implements Value {
    }

    record Text(String value) implements Value {
    }

    record Entity(Environment environment) implements Value {
    }

    record Array(List<Value> elements) implements Value {
        public Array {
            elements = List.copyOf(elements);
        }

        public Value get(double index) {
            if (elements.isEmpty()) {
                return ZERO;
            }

            return elements.get(Math.max(0, (int) index) % elements.size());
        }
    }
}
