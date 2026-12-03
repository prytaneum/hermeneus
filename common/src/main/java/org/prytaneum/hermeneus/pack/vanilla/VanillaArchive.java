package org.prytaneum.hermeneus.pack.vanilla;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

final class VanillaArchive {

    private static final String RESOURCE_PACK = "resource_pack";

    private VanillaArchive() {
    }

    static int extract(Path archive, Path target) throws IOException {
        try (FileSystem zip = FileSystems.newFileSystem(archive)) {
            Path pack = zip.getPath(RESOURCE_PACK);
            List<Path> files;

            try (Stream<Path> walk = Files.walk(pack)) {
                files = walk.filter(Files::isRegularFile).toList();
            }

            for (Path file : files) {
                Path copy = target.resolve(pack.relativize(file).toString());
                Files.createDirectories(copy.getParent());
                Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
            }

            return files.size();
        }
    }
}
