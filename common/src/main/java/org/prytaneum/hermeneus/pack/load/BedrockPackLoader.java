package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import org.prytaneum.hermeneus.pack.BedrockPack;

public final class BedrockPackLoader {

    private BedrockPackLoader() {
    }

    public static Optional<BedrockPack> load(Path path) throws IOException {
        Optional<PackRoot> opened = PackRoot.open(path);

        if (opened.isEmpty()) {
            return Optional.empty();
        }

        try (PackRoot root = opened.get()) {
            return ManifestParser.parse(path, root.path(), root.path().resolve(PackRoot.MANIFEST));
        }
    }
}
