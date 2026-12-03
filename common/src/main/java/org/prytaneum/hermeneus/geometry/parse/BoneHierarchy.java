package org.prytaneum.hermeneus.geometry.parse;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.prytaneum.hermeneus.geometry.Bone;

final class BoneHierarchy {

    private BoneHierarchy() {
    }

    static List<Bone> repair(List<Bone> bones, Consumer<String> problems) {
        var byName = new LinkedHashMap<String, Bone>();

        for (Bone bone : bones) {
            if (byName.putIfAbsent(bone.name(), bone) != null) {
                problems.accept("Skipped a second bone named '" + bone.name() + "'");
            }
        }

        for (Bone bone : List.copyOf(byName.values())) {
            if (bone.parent() != null && !byName.containsKey(bone.parent())) {
                byName.put(bone.name(), bone.withParent(null));
                problems.accept("Bone '" + bone.name() + "' has the missing parent '" + bone.parent()
                    + "', attached to the root");
            }
        }

        for (Bone start : List.copyOf(byName.values())) {
            breakCycle(byName.get(start.name()), byName, problems);
        }

        return parentFirst(byName);
    }

    private static List<Bone> parentFirst(Map<String, Bone> byName) {
        var ordered = new LinkedHashMap<String, Bone>();

        for (Bone bone : byName.values()) {
            var chain = new ArrayDeque<Bone>();
            Bone current = bone;

            while (current != null && !ordered.containsKey(current.name())) {
                chain.push(current);
                current = current.parent() == null ? null : byName.get(current.parent());
            }

            chain.forEach(ancestor -> ordered.put(ancestor.name(), ancestor));
        }

        return List.copyOf(ordered.values());
    }

    private static void breakCycle(Bone start, LinkedHashMap<String, Bone> byName, Consumer<String> problems) {
        var path = new HashSet<String>();
        Bone current = start;

        while (current.parent() != null) {
            path.add(current.name());

            if (path.contains(current.parent())) {
                byName.put(current.name(), current.withParent(null));
                problems.accept("Bone '" + current.name() + "' closes a parent cycle through '" + current.parent()
                    + "', attached to the root");
                return;
            }

            current = byName.get(current.parent());
        }
    }
}
