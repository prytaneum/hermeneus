package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

record PackRoot(Path path, @Nullable FileSystem archive) implements AutoCloseable {

    static final String MANIFEST = "manifest.json";

    static Optional<PackRoot> open(Path source) throws IOException {
        if (Files.isDirectory(source)) {
            return locate(source).map(root -> new PackRoot(root, null));
        }

        var file = source.getFileName().toString().toLowerCase(Locale.ROOT);

        if (!file.endsWith(".mcpack") && !file.endsWith(".zip")) {
            return Optional.empty();
        }

        FileSystem archive = FileSystems.newFileSystem(source);
        Optional<PackRoot> root = Optional.empty();

        try {
            root = locate(archive.getPath("/")).map(path -> new PackRoot(path, archive));
        } finally {
            if (root.isEmpty()) {
                archive.close();
            }
        }

        return root;
    }

    @Override
    public void close() throws IOException {
        if (archive != null) {
            archive.close();
        }
    }

    private static Optional<Path> locate(Path top) throws IOException {
        if (Files.exists(top.resolve("pack.mcmeta"))) {
            return Optional.empty();
        }

        if (Files.exists(top.resolve(MANIFEST))) {
            return Optional.of(top);
        }

        try (Stream<Path> children = Files.list(top)) {
            return children.filter(child -> Files.exists(child.resolve(MANIFEST))).sorted().findFirst();
        }
    }
}
