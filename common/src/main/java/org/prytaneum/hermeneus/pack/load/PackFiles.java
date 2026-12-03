package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

final class PackFiles {

    private PackFiles() {
    }

    static byte[] read(Path file, int maxBytes) throws IOException {
        try (var input = Files.newInputStream(file)) {
            byte[] content = input.readNBytes(maxBytes + 1);

            if (content.length > maxBytes) {
                throw new IOException(file + " is larger than " + maxBytes + " bytes");
            }

            return content;
        }
    }

    static String readText(Path file, int maxBytes) throws IOException {
        return new String(read(file, maxBytes), StandardCharsets.UTF_8);
    }
}
