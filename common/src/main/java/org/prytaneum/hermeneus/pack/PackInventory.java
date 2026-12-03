package org.prytaneum.hermeneus.pack;

import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

public record PackInventory(SortedMap<String, Integer> filesPerFolder) {

    public PackInventory {
        filesPerFolder = Collections.unmodifiableSortedMap(new TreeMap<>(filesPerFolder));
    }

    public String summary() {
        if (filesPerFolder.isEmpty()) {
            return "no folders";
        }

        return filesPerFolder.entrySet().stream()
            .map(entry -> entry.getKey() + " " + entry.getValue())
            .collect(Collectors.joining(", "));
    }
}
