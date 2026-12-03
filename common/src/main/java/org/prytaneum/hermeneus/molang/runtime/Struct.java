package org.prytaneum.hermeneus.molang.runtime;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

public final class Struct implements Value {

    private static final int MAX_COPIED_MEMBERS = 4096;

    private final Map<String, Value> members = new HashMap<>();

    public @Nullable Value get(List<String> path) {
        Value current = this;

        for (String member : path) {
            if (!(current instanceof Struct struct)) {
                return null;
            }

            current = struct.members.get(member);
        }

        return current;
    }

    public void set(List<String> path, Value value) {
        Struct struct = this;
        int last = path.size() - 1;

        for (int i = 0; i < last; i++) {
            String member = path.get(i);
            Struct child = struct.members.get(member) instanceof Struct existing ? existing : new Struct();
            struct.members.put(member, child);
            struct = child;
        }

        struct.members.put(path.get(last), value instanceof Struct other ? other.copy(new int[1]) : value);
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
