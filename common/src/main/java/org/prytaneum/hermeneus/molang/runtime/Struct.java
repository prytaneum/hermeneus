package org.prytaneum.hermeneus.molang.runtime;

import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

public final class Struct implements Value {

    private static final int MAX_COPIED_MEMBERS = 4096;

    private final Map<String, Value> members = new HashMap<>();

    public @Nullable Value get(String path) {
        Value current = this;
        int start = 0;

        while (current instanceof Struct struct) {
            int dot = path.indexOf('.', start);
            current = struct.members.get(dot < 0 ? path.substring(start) : path.substring(start, dot));

            if (dot < 0) {
                return current;
            }

            start = dot + 1;
        }

        return null;
    }

    public void set(String path, Value value) {
        Struct struct = this;
        int start = 0;
        int dot;

        while ((dot = path.indexOf('.', start)) >= 0) {
            String member = path.substring(start, dot);
            Struct child = struct.members.get(member) instanceof Struct existing ? existing : new Struct();
            struct.members.put(member, child);
            struct = child;
            start = dot + 1;
        }

        struct.members.put(path.substring(start), value instanceof Struct other ? other.copy(new int[1]) : value);
    }

    private Struct copy(int[] copied) {
        var copy = new Struct();

        for (Map.Entry<String, Value> member : members.entrySet()) {
            if (++copied[0] > MAX_COPIED_MEMBERS) {
                throw new IllegalStateException("Struct has more than " + MAX_COPIED_MEMBERS + " members to copy");
            }

            Value value = member.getValue();
            copy.members.put(member.getKey(), value instanceof Struct struct ? struct.copy(copied) : value);
        }

        return copy;
    }
}
