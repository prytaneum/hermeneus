package org.prytaneum.hermeneus.pack.repository;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.prytaneum.hermeneus.pack.BedrockPack;

public final class BedrockPacks {

    private static final Map<Path, Map<String, BedrockPack>> BY_FOLDER = new ConcurrentHashMap<>();

    private BedrockPacks() {
    }

    public static Optional<BedrockPack> find(String id) {
        return BY_FOLDER.values().stream()
            .map(packs -> packs.get(id))
            .filter(Objects::nonNull)
            .findFirst();
    }

    public static List<BedrockPack> all() {
        return BY_FOLDER.values().stream()
            .flatMap(packs -> packs.values().stream())
            .sorted(Comparator.comparing(BedrockPack::name))
            .toList();
    }

    static void replace(Path folder, Map<String, BedrockPack> packs) {
        BY_FOLDER.put(folder, Map.copyOf(packs));
    }
}
