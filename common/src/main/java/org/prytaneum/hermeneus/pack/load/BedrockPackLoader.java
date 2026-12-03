package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

import org.prytaneum.hermeneus.pack.BedrockPack;

public final class BedrockPackLoader {

    private static final String MANIFEST = "manifest.json";

    private BedrockPackLoader() {
    }

    public static Optional<BedrockPack> load(Path path) throws IOException {
        if (Files.isDirectory(path)) {
            return read(path, path);
        }

        var file = path.getFileName().toString().toLowerCase(Locale.ROOT);

        if (!file.endsWith(".mcpack") && !file.endsWith(".zip")) {
            return Optional.empty();
        }

        try (var zip = FileSystems.newFileSystem(path)) {
            return read(path, zip.getPath("/"));
        }
    }

    private static Optional<BedrockPack> read(Path source, Path top) throws IOException {
        if (Files.exists(top.resolve("pack.mcmeta"))) {
            return Optional.empty();
        }

        Optional<Path> root = findRoot(top);

        if (root.isEmpty()) {
            return Optional.empty();
        }
        return ManifestParser.parse(source, root.get(), root.get().resolve(MANIFEST));
    }

    private static Optional<Path> findRoot(Path top) throws IOException {
        if (Files.exists(top.resolve(MANIFEST))) {
            return Optional.of(top);
        }

        try (Stream<Path> children = Files.list(top)) {
            return children.filter(child -> Files.exists(child.resolve(MANIFEST))).sorted().findFirst();
        }
    }
}
